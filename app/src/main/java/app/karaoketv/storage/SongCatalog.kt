/** Каталог: каналы пользователя, их песни и обновление из YouTube. */
package app.karaoketv.storage

import app.karaoketv.diagnostics.Journal
import app.karaoketv.search.SongIndex
import app.karaoketv.youtube.ChannelSongLoader
import java.text.Collator
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val RECENT_SONGS_LIMIT = 30
private const val MAX_PAGES_WITH_NEW_SONGS = 10

enum class ChannelStatus { LOADING, FAILED }

/** Загрузка идёт в собственной области: она не прерывается при смене экранов. Методы вызываются из главного потока. */
class SongCatalog(private val songDao: SongDao, private val channelDao: ChannelDao) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val channelSongLoader = ChannelSongLoader()
    private val nameOrder = Collator.getInstance(Locale.forLanguageTag("ru"))
    private val loadings = mutableMapOf<String, Job>()
    private val mutableStatuses = MutableStateFlow<Map<String, ChannelStatus>>(emptyMap())

    val statuses: StateFlow<Map<String, ChannelStatus>> = mutableStatuses

    val channels: Flow<List<ChannelWithSongCount>> = channelDao.observeAll().distinctUntilChanged()

    /** null, пока поиск готовится после запуска. */
    val songs: StateFlow<SongIndex?> = songDao.observeAll()
        .distinctUntilChanged()
        .map { songs -> SongIndex(sortedByName(songs)) }
        .flowOn(Dispatchers.Default)
        .stateIn(scope, SharingStarted.Eagerly, initialValue = null)

    val recentSongs: Flow<List<Song>> = songDao.observeRecent(RECENT_SONGS_LIMIT).distinctUntilChanged()

    val favoriteSongs: Flow<List<Song>> = songDao.observeFavorites().distinctUntilChanged()

    /** Песня с YouTube попадает в каталог, когда её включили или добавили в избранное: дальше её находит обычный поиск. */
    fun setFavorite(song: Song, isFavorite: Boolean) {
        scope.launch {
            if (isFavorite) {
                songDao.addIfMissing(song)
                songDao.addFavorite(FavoriteSong(song.videoId, addedAt = System.currentTimeMillis()))
            } else {
                songDao.removeFavorite(song.videoId)
            }
        }
    }

    fun markPlayed(song: Song) {
        scope.launch {
            songDao.addIfMissing(song)
            songDao.saveRecent(RecentSong(song.videoId, playedAt = System.currentTimeMillis()))
        }
    }

    /** Каналы ждут готовности поиска, иначе на слабой приставке они отнимают у него процессор. */
    fun refresh() {
        scope.launch {
            songs.filterNotNull().first()
            channelDao.all().forEach(::startLoading)
        }
    }

    fun addChannel(channel: Channel) {
        scope.launch {
            channelDao.add(channel)
            Journal.event("channels", "Добавлен канал ${channel.name} (${channel.url})")
            startLoading(channel)
        }
    }

    fun removeChannel(url: String) {
        scope.launch {
            loadings.remove(url)?.cancelAndJoin()
            channelDao.remove(url)
            Journal.event("channels", "Удалён канал $url")
            mutableStatuses.update { it - url }
        }
    }

    /** Ключ дорогой, поэтому вычисляется один раз на песню, а не при каждом сравнении. */
    private fun sortedByName(songs: List<Song>): List<Song> = songs
        .map { it to nameOrder.getCollationKey(it.name) }
        .sortedBy { (_, nameKey) -> nameKey }
        .map { (song, _) -> song }

    private fun startLoading(channel: Channel) {
        if (loadings[channel.url]?.isActive == true) return
        loadings[channel.url] = scope.launch {
            mutableStatuses.update { it + (channel.url to ChannelStatus.LOADING) }
            try {
                loadSongs(channel)
                mutableStatuses.update { it - channel.url }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Journal.problem("channels", "Не удалось обновить канал ${channel.name} (${channel.url})", error)
                mutableStatuses.update { it + (channel.url to ChannelStatus.FAILED) }
            }
        }
    }

    private suspend fun loadSongs(channel: Channel) = withContext(Dispatchers.IO) {
        val content = channelSongLoader.load(channel.url)
        content.avatarUrl?.let { channelDao.saveAvatar(channel.url, it) }
        val pages = if (channel.isFullyLoaded) content.songPages.take(MAX_PAGES_WITH_NEW_SONGS) else content.songPages
        for (songs in pages) {
            ensureActive()
            val hasSavedSongs = songDao.countSaved(songs.map(Song::videoId)) > 0
            songDao.save(songs)
            if (channel.isFullyLoaded && hasSavedSongs) break
        }
        channelDao.markFullyLoaded(channel.url)
    }
}
