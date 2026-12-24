/** Переходы между поиском, каналами, плеером, обновлением и сообщением о проблеме. */
package app.karaoketv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.tv.material3.Surface
import app.karaoketv.R
import app.karaoketv.storage.ChannelStatus
import app.karaoketv.storage.ColorTheme
import app.karaoketv.storage.Song
import app.karaoketv.storage.Settings
import app.karaoketv.storage.SongCatalog
import app.karaoketv.update.AppUpdater
import app.karaoketv.update.Release
import kotlinx.coroutines.launch

@Composable
fun KaraokeApp(catalog: SongCatalog, theme: ColorTheme, onThemeChange: (ColorTheme) -> Unit) {
    val savedChannels by catalog.channels.collectAsStateWithLifecycle(initialValue = null)
    val songs by catalog.songs.collectAsStateWithLifecycle()
    val savedRecentSongs by catalog.recentSongs.collectAsStateWithLifecycle(initialValue = null)
    val savedFavoriteSongs by catalog.favoriteSongs.collectAsStateWithLifecycle(initialValue = null)
    val statuses by catalog.statuses.collectAsStateWithLifecycle()
    val channelsByUrl = remember(savedChannels) {
        savedChannels.orEmpty().associate { it.channel.url to it.channel }
    }
    var openFolder by remember { mutableStateOf<SongFolder?>(null) }
    var query by remember { mutableStateOf(SongQuery()) }
    val youTubeSearch = remember { YouTubeSearch() }
    var songQueue by remember { mutableStateOf<SongQueue?>(null) }
    var isQueueOpen by remember { mutableStateOf(false) }
    var selectedRowKey by remember { mutableStateOf<String?>(null) }
    var playedFolder by remember { mutableStateOf<SongFolder?>(null) }
    // Null до первого выбора человека: без каналов приложение начинает с их поиска, но не удерживает на нём.
    var areChannelsOpen by remember { mutableStateOf<Boolean?>(null) }
    var isReturnFromChannels by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val updater = remember { AppUpdater(context) }
    val settings = remember { Settings(context) }
    var isKinescopeOn by remember { mutableStateOf(settings.isKinescopeOn) }
    var newRelease by remember { mutableStateOf<Release?>(null) }
    var isUpdateOpen by remember { mutableStateOf(false) }
    var reportedProblem by remember { mutableStateOf<String?>(null) }

    fun play(queue: SongQueue) {
        songQueue = queue
        isReturnFromChannels = false
        catalog.markPlayed(queue.current)
    }

    // Приложение может жить в фоне неделями, поэтому выпуск проверяется при каждом возвращении на экран.
    LifecycleStartEffect(updater) {
        val check = lifecycleScope.launch { updater.findNewRelease()?.let { newRelease = it } }
        onStopOrDispose { check.cancel() }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        val channels = savedChannels ?: return@Surface
        val recentSongs = savedRecentSongs ?: return@Surface
        val favoriteSongs = savedFavoriteSongs ?: return@Surface
        val folders = mapOf(SongFolder.RECENT to recentSongs, SongFolder.FAVORITE to favoriteSongs)
        val queue = songQueue
        val problem = reportedProblem
        val release = newRelease
        when {
            problem != null -> {
                BackHandler { reportedProblem = null }
                ReportScreen(problem)
            }
            isUpdateOpen && release != null -> {
                BackHandler { isUpdateOpen = false }
                UpdateScreen(release, updater)
            }
            queue != null -> {
                val song = queue.current
                BackHandler { songQueue = null }
                val isFavorite = favoriteSongs.any { it.videoId == song.videoId }
                key(song.videoId) {
                    PlayerScreen(
                        queue = queue,
                        channelsByUrl = channelsByUrl,
                        isQueueOpen = isQueueOpen,
                        isFavorite = isFavorite,
                        isKinescopeOn = isKinescopeOn,
                        onFavoriteToggle = { catalog.setFavorite(song, !isFavorite) },
                        onQueueOpenChange = { isQueueOpen = it },
                        onSongSelected = { position -> play(queue.copy(position = position)) },
                        onReport = { reportedProblem = it },
                        onClose = { songQueue = null },
                    )
                }
            }
            areChannelsOpen ?: channels.isEmpty() -> {
                BackHandler {
                    areChannelsOpen = false
                    isReturnFromChannels = true
                }
                ChannelsScreen(
                    channels = channels,
                    statuses = statuses,
                    onAdd = { channel ->
                        areChannelsOpen = true
                        catalog.addChannel(channel)
                    },
                    onRemove = catalog::removeChannel,
                )
            }
            else -> {
                BackHandler(enabled = query.text.isNotEmpty()) { query = SongQuery() }
                val shownFolder = openFolder?.takeIf { folders.getValue(it).isNotEmpty() }
                // Опустевшая папка закрывается насовсем, а не до следующей добавленной песни.
                LaunchedEffect(shownFolder) { openFolder = shownFolder }
                SearchScreen(
                    songs = songs,
                    folders = folders,
                    openFolder = shownFolder,
                    channelsByUrl = channelsByUrl,
                    query = query,
                    youTubeSearch = youTubeSearch,
                    selectedRowKey = selectedRowKey,
                    returnFolder = playedFolder,
                    isReturnFromChannels = isReturnFromChannels,
                    noSongsText = when {
                        channels.isEmpty() -> R.string.no_channels
                        ChannelStatus.LOADING in statuses.values -> R.string.songs_loading
                        ChannelStatus.FAILED in statuses.values -> R.string.songs_unavailable
                        else -> R.string.no_songs
                    },
                    onFolderChange = { openFolder = it },
                    onFolderPlay = { folder ->
                        selectedRowKey = null
                        playedFolder = folder
                        play(SongQueue(folders.getValue(folder)))
                    },
                    onQueryChange = { change ->
                        openFolder = null
                        query = change(query)
                    },
                    onSongSelected = { rowKey, selectedSong ->
                        selectedRowKey = rowKey
                        playedFolder = null
                        play(SongQueue(listOf(selectedSong)))
                    },
                    onFavoriteChange = catalog::setFavorite,
                    onChannelsOpen = {
                        selectedRowKey = null
                        playedFolder = null
                        openFolder = null
                        areChannelsOpen = true
                    },
                    theme = theme,
                    onThemeChange = onThemeChange,
                    isKinescopeOn = isKinescopeOn,
                    onKinescopeChange = {
                        isKinescopeOn = it
                        settings.isKinescopeOn = it
                    },
                    newVersion = release?.version,
                    onUpdateOpen = { rowKey ->
                        selectedRowKey = rowKey
                        playedFolder = null
                        isUpdateOpen = true
                    },
                    onReport = { rowKey ->
                        selectedRowKey = rowKey
                        playedFolder = null
                        reportedProblem = ""
                    },
                )
            }
        }
    }
}
