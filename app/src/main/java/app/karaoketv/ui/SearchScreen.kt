/** Экран поиска песен: папки, а после набора — песни из каналов или, если их нет, с YouTube. */
package app.karaoketv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.karaoketv.R
import app.karaoketv.search.SearchResult
import app.karaoketv.search.SongIndex
import app.karaoketv.search.typedReading
import app.karaoketv.search.unknownResult
import app.karaoketv.storage.Channel
import app.karaoketv.storage.ColorTheme
import app.karaoketv.storage.Song
import app.karaoketv.storage.VideoEffect
import app.karaoketv.youtube.FoundSong

private const val ROWS_ABOVE_FOCUSED = 3
private const val SECONDS_IN_MINUTE = 60
private val FOLDER_SPACING = 20.dp
private val FOLDER_WIDTHS = listOf(160.dp, 142.dp, 132.dp)
private const val WELCOME_CAPTION = "はじめまして"
private const val SEARCH_CAPTION = "うたをさがす"
private const val YOUTUBE_CAPTION = "ユーチューブ"
private const val VOICE_CAPTION = "マイク"

private sealed interface ListRow {
    val key: String

    data class Title(override val key: String, val textResource: Int) : ListRow
    data class PlayFolderRow(override val key: String, val folder: SongFolder, val songCount: Int) : ListRow
    data class SongRow(override val key: String, val song: Song) : ListRow
    data class FoundSongRow(override val key: String, val found: FoundSong) : ListRow
    data class SuggestionRow(override val key: String, val text: String) : ListRow
    data object YouTubeRow : ListRow {
        override val key = "youtube"
    }
    data class UpdateRow(val version: String) : ListRow {
        override val key = "update"
    }
    data object ThemeRow : ListRow {
        override val key = "theme"
    }
    data object VideoEffectRow : ListRow {
        override val key = "videoEffect"
    }
    data object ReportRow : ListRow {
        override val key = "report"
    }
    data class Folders(override val key: String, val songs: Map<SongFolder, List<Song>>) : ListRow
    data class NoticeRow(override val key: String, val textResource: Int) : ListRow
}

/**
 * Строка поиска. [isOnYouTube] — человек сам перешёл к YouTube, хотя в каналах что-то нашлось.
 * [previous] — запрос, к которому возвращает «Назад».
 */
data class SongQuery(val text: String = "", val isOnYouTube: Boolean = false, val previous: SongQuery? = null)

/**
 * [selectedRowKey] — строка, с которой песню запустили в прошлый раз: на неё возвращается фокус.
 * [returnFolder] — папка, которую слушали целиком: фокус возвращается на её карточку.
 * [isReturnFromChannels] — фокус возвращается на папку каналов.
 * Удержание песни добавляет её в избранное или убирает оттуда, удержание папки и первая строка
 * внутри неё включают все её песни.
 * [songs] — null, пока поиск готовится после запуска.
 * [noSongsText] — объяснение, почему песен нет.
 * [newVersion] — выпуск, до которого можно обновиться.
 */
@Composable
fun SearchScreen(
    songs: SongIndex?,
    folders: Map<SongFolder, List<Song>>,
    openFolder: SongFolder?,
    channelsByUrl: Map<String, Channel>,
    query: SongQuery,
    youTubeSearch: YouTubeSearch,
    selectedRowKey: String?,
    returnFolder: SongFolder?,
    isReturnFromChannels: Boolean,
    noSongsText: Int,
    onFolderChange: (SongFolder?) -> Unit,
    onFolderPlay: (SongFolder) -> Unit,
    onQueryChange: (change: (SongQuery) -> SongQuery) -> Unit,
    onSongSelected: (rowKey: String, song: Song) -> Unit,
    onFavoriteChange: (song: Song, isFavorite: Boolean) -> Unit,
    onChannelsOpen: () -> Unit,
    theme: ColorTheme,
    onThemeChange: (ColorTheme) -> Unit,
    videoEffect: VideoEffect,
    onVideoEffectChange: (VideoEffect) -> Unit,
    newVersion: String?,
    onUpdateOpen: (rowKey: String) -> Unit,
    onReport: (rowKey: String) -> Unit,
) {
    val searchResult = remember(songs, query) { songs?.search(query.text) ?: unknownResult(query.text) }
    val isOnYouTube = songs != null && query.text.isNotBlank() && (query.isOnYouTube || searchResult.songs.isEmpty())
    val youTubeResults = if (isOnYouTube) youTubeSearch.resultsFor(query.text) else null
    val rows = remember(songs, folders, openFolder, searchResult, youTubeResults, noSongsText, newVersion) {
        listRows(songs, folders, openFolder, searchResult, youTubeResults, noSongsText, newVersion)
    }
    val firstSuggestion = (youTubeResults as? YouTubeResults.Suggestions)?.texts?.firstOrNull()
    val shownText = firstSuggestion?.let { typedReading(it, query.text) }?.uppercase() ?: searchResult.text
    val favoriteSongs = folders.getValue(SongFolder.FAVORITE)
    val favoriteIds = remember(favoriteSongs) { favoriteSongs.map(Song::videoId).toSet() }
    val focusManager = LocalFocusManager.current
    var isWaitingForRelease by remember { mutableStateOf(false) }
    val firstKeyFocus = remember { FocusRequester() }
    val selectedRowFocus = remember { FocusRequester() }
    val folderFocus = remember { FocusRequester() }
    val channelsFocus = remember { FocusRequester() }
    val youTubeFocus = remember { FocusRequester() }
    var isWaitingForYouTube by remember { mutableStateOf(false) }
    var focusedFolder by remember {
        mutableStateOf(returnFolder?.takeIf { folders.getValue(it).isNotEmpty() })
    }
    val initialQuery = remember { query }
    val returnRowIndex = remember { rows.indexOfFirst { it.key == selectedRowKey } }
    val voiceInput = rememberVoiceInput { variants ->
        onQueryChange { SongQuery((songs?.bestQuery(variants) ?: variants.first()).uppercase()) }
    }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (returnRowIndex - ROWS_ABOVE_FOCUSED).coerceAtLeast(0),
    )

    LaunchedEffect(query) {
        if (query != initialQuery) listState.scrollToItem(0)
    }

    LaunchedEffect(query.text, isOnYouTube, songs) {
        if (isOnYouTube) youTubeSearch.load(query.text, songs)
    }

    // Выбранная строка исчезает, поэтому фокус ждёт на клавиатуре, а затем переходит к найденному.
    LaunchedEffect(isWaitingForYouTube, youTubeResults) {
        if (!isWaitingForYouTube || youTubeResults == YouTubeResults.Searching) return@LaunchedEffect
        if (rows.any(::isFromYouTube)) {
            listState.scrollToItem(0)
            withFrameNanos {}
            youTubeFocus.requestFocus()
        }
        isWaitingForYouTube = false
    }

    fun searchOnYouTube(text: String) {
        firstKeyFocus.requestFocus()
        isWaitingForYouTube = true
        onQueryChange { SongQuery(text, isOnYouTube = true, previous = it) }
    }

    LaunchedEffect(focusedFolder) {
        if (focusedFolder == null) return@LaunchedEffect
        listState.scrollToItem(0)
        withFrameNanos {}
        folderFocus.requestFocus()
        focusedFolder = null
    }

    fun switchFolder(from: SongFolder?, to: SongFolder?) {
        focusedFolder = to ?: from
        onFolderChange(to)
    }

    fun changeFavorite(song: Song, isFavorite: Boolean) {
        // Строка исчезнет из избранного: фокус заранее уходит с неё,
        // а отпускание кнопки не должно сработать на новом месте.
        if (openFolder == SongFolder.FAVORITE) {
            isWaitingForRelease = true
            if (favoriteSongs.size == 1) {
                firstKeyFocus.requestFocus()
            } else {
                val isLastRow = song.videoId == favoriteSongs.last().videoId
                focusManager.moveFocus(if (isLastRow) FocusDirection.Up else FocusDirection.Down)
            }
        }
        onFavoriteChange(song, isFavorite)
    }

    BackHandler(enabled = openFolder != null) { switchFolder(from = openFolder, to = null) }

    BackHandler(enabled = query.previous != null) {
        firstKeyFocus.requestFocus()
        isWaitingForYouTube = false
        onQueryChange { it.previous ?: SongQuery() }
    }

    BackHandler(enabled = voiceInput?.status == VoiceStatus.LISTENING) { voiceInput?.cancel() }

    val isListening = voiceInput?.status == VoiceStatus.LISTENING
    val caption = when {
        isListening -> VOICE_CAPTION
        isOnYouTube -> YOUTUBE_CAPTION
        searchResult.text.isNotBlank() -> SEARCH_CAPTION
        openFolder != null -> openFolder.caption
        channelsByUrl.isEmpty() -> WELCOME_CAPTION
        else -> SEARCH_CAPTION
    }

    KeyboardAndList(
        query = shownText,
        caption = caption,
        isOnLandscape = searchResult.text.isBlank() && openFolder == null && !isListening,
        hint = stringResource((voiceInput?.status ?: VoiceStatus.IDLE).hint),
        firstKeyFocus = firstKeyFocus,
        onQueryEdit = { edit ->
            voiceInput?.cancel()
            isWaitingForYouTube = false
            onQueryChange { SongQuery(edit(it.text)) }
        },
        modifier = Modifier.onPreviewKeyEvent { event ->
            val isIgnored = isWaitingForRelease
            if (event.type == KeyEventType.KeyUp) isWaitingForRelease = false
            isIgnored
        },
        listState = listState,
        belowKeyboard = {
            if (voiceInput != null) {
                val startVoiceInput = rememberVoiceStart(voiceInput)
                KeyboardKey(
                    text = stringResource(if (isListening) R.string.voice_listening else R.string.voice),
                    width = KEYBOARD_WIDTH,
                    containerColor = LocalKaraokeColors.current.cover,
                    contentColor = Color.White,
                    icon = R.drawable.microphone,
                    onClick = {
                        onQueryChange { SongQuery() }
                        startVoiceInput()
                    },
                )
            }
        },
    ) {
        if (isListening) {
            item(key = "voice") { VoicePrompt(Modifier.fillParentMaxSize()) }
            return@KeyboardAndList
        }
        val firstYouTubeRow = rows.firstOrNull(::isFromYouTube)
        items(rows, key = ListRow::key) { row ->
            val youTubeModifier = if (row == firstYouTubeRow) Modifier.focusRequester(youTubeFocus) else Modifier
            when (row) {
                is ListRow.Title -> ListTitle(stringResource(row.textResource))
                is ListRow.NoticeRow -> Notice(stringResource(row.textResource), Modifier.fillMaxWidth())
                is ListRow.Folders -> Row(
                    modifier = Modifier.padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(FOLDER_SPACING),
                ) {
                    row.songs.entries.forEachIndexed { index, (folder, folderSongs) ->
                        FolderCard(
                            title = stringResource(folder.title),
                            details = stringResource(R.string.channel_songs, folderSongs.size),
                            cover = folder.cover,
                            width = FOLDER_WIDTHS[index],
                            onClick = { switchFolder(from = null, to = folder) },
                            modifier = if (folder == focusedFolder) Modifier.focusRequester(folderFocus) else Modifier,
                            onLongClick = { onFolderPlay(folder) },
                        )
                    }
                    FolderCard(
                        title = stringResource(R.string.channels),
                        details = stringResource(R.string.channel_count, channelsByUrl.size),
                        cover = R.drawable.cover_channels,
                        width = FOLDER_WIDTHS[row.songs.size],
                        onClick = onChannelsOpen,
                        modifier = Modifier.focusRequester(channelsFocus),
                    )
                }
                is ListRow.SuggestionRow -> TwoLineRow(
                    title = row.text,
                    details = null,
                    icon = { ActionIcon(R.drawable.search) },
                    onClick = { searchOnYouTube(row.text.uppercase()) },
                    modifier = youTubeModifier,
                )
                ListRow.YouTubeRow -> TwoLineRow(
                    title = stringResource(R.string.youtube_search),
                    details = stringResource(R.string.youtube_search_reason),
                    icon = { ActionIcon(R.drawable.search) },
                    onClick = { searchOnYouTube(query.text) },
                )
                is ListRow.UpdateRow -> TwoLineRow(
                    title = stringResource(R.string.update_available, row.version),
                    details = stringResource(R.string.update_reason),
                    icon = { ActionIcon(R.drawable.update) },
                    onClick = { onUpdateOpen(row.key) },
                    modifier = if (row.key == selectedRowKey) Modifier.focusRequester(selectedRowFocus) else Modifier,
                )
                ListRow.ThemeRow -> {
                    val isEvening = theme == ColorTheme.EVENING
                    TwoLineRow(
                        title = stringResource(if (isEvening) R.string.theme_evening else R.string.theme_day),
                        details = stringResource(if (isEvening) R.string.theme_evening_action else R.string.theme_day_action),
                        onClick = { onThemeChange(if (isEvening) ColorTheme.DAY else ColorTheme.EVENING) },
                        icon = { ActionIcon(if (isEvening) R.drawable.moon else R.drawable.sun) },
                    )
                }
                ListRow.VideoEffectRow -> {
                    val (title, action, next) = when (videoEffect) {
                        VideoEffect.NONE ->
                            Triple(R.string.effect_none, R.string.effect_none_action, VideoEffect.KINESCOPE)
                        VideoEffect.KINESCOPE ->
                            Triple(R.string.effect_kinescope, R.string.effect_kinescope_action, VideoEffect.NEON)
                        VideoEffect.NEON ->
                            Triple(R.string.effect_neon, R.string.effect_neon_action, VideoEffect.NONE)
                    }
                    TwoLineRow(
                        title = stringResource(title),
                        details = stringResource(action),
                        onClick = { onVideoEffectChange(next) },
                        icon = { ActionIcon(R.drawable.television) },
                    )
                }
                ListRow.ReportRow -> TwoLineRow(
                    title = stringResource(R.string.report_problem),
                    details = null,
                    icon = { ActionIcon(R.drawable.report) },
                    onClick = { onReport(row.key) },
                    modifier = if (row.key == selectedRowKey) Modifier.focusRequester(selectedRowFocus) else Modifier,
                )
                is ListRow.FoundSongRow -> {
                    val (song, channelName, channelAvatarUrl, durationSeconds) = row.found
                    val isFavorite = song.videoId in favoriteIds
                    val isReturnRow = returnRowIndex >= 0 && row.key == selectedRowKey
                    TwoLineRow(
                        title = song.name,
                        details = "$channelName · ${durationText(durationSeconds)}",
                        onClick = { onSongSelected(row.key, song) },
                        modifier = youTubeModifier
                            .then(if (isReturnRow) Modifier.focusRequester(selectedRowFocus) else Modifier),
                        onLongClick = { changeFavorite(song, !isFavorite) },
                        icon = { ChannelIcon(channelName, channelAvatarUrl) },
                        mark = if (isFavorite) ({ FavoriteIcon() }) else null,
                    )
                }
                is ListRow.PlayFolderRow -> TwoLineRow(
                    title = stringResource(R.string.play_folder),
                    details = stringResource(R.string.channel_songs, row.songCount),
                    onClick = { onFolderPlay(row.folder) },
                    modifier = Modifier.focusRequester(folderFocus),
                    icon = { ActionIcon(R.drawable.play) },
                )
                is ListRow.SongRow -> {
                    val isFirstInFolder = openFolder != null && row == rows.first { it !is ListRow.Title }
                    val isReturnRow = returnRowIndex >= 0 && row.key == selectedRowKey
                    val isFavorite = row.song.videoId in favoriteIds
                    TwoLineRow(
                        title = row.song.name,
                        details = null,
                        onClick = { onSongSelected(row.key, row.song) },
                        modifier = Modifier
                            .then(if (isReturnRow) Modifier.focusRequester(selectedRowFocus) else Modifier)
                            .then(if (isFirstInFolder) Modifier.focusRequester(folderFocus) else Modifier),
                        onLongClick = { changeFavorite(row.song, !isFavorite) },
                        icon = { SongIcon(row.song, channelsByUrl[row.song.channelUrl]) },
                        mark = if (isFavorite) ({ FavoriteIcon() }) else null,
                    )
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        when {
            returnRowIndex >= 0 -> selectedRowFocus
            openFolder != null || focusedFolder != null -> folderFocus
            isReturnFromChannels -> channelsFocus
            else -> firstKeyFocus
        }.requestFocus()
    }
}

private fun isFromYouTube(row: ListRow): Boolean = row is ListRow.SuggestionRow || row is ListRow.FoundSongRow

private fun durationText(seconds: Long): String =
    "${seconds / SECONDS_IN_MINUTE}:${(seconds % SECONDS_IN_MINUTE).toString().padStart(2, '0')}"

private fun listRows(
    songs: SongIndex?,
    folders: Map<SongFolder, List<Song>>,
    openFolder: SongFolder?,
    searchResult: SearchResult,
    youTubeResults: YouTubeResults?,
    noSongsText: Int,
    newVersion: String?,
): List<ListRow> = buildList {
    if (searchResult.text.isNotBlank()) {
        val title = when (youTubeResults) {
            null -> if (songs == null) R.string.songs_loading else R.string.found_songs
            YouTubeResults.Searching -> R.string.youtube_searching
            YouTubeResults.Failed -> R.string.youtube_failed
            is YouTubeResults.Suggestions ->
                if (youTubeResults.texts.isEmpty()) R.string.youtube_nothing_found else R.string.youtube_choose
            is YouTubeResults.Songs ->
                if (youTubeResults.songs.isEmpty()) R.string.youtube_nothing_found else R.string.youtube_found
        }
        add(ListRow.Title("title:found", title))
        when (youTubeResults) {
            null -> {
                searchResult.songs.mapTo(this) { ListRow.SongRow("found:${it.videoId}", it) }
                if (songs != null) add(ListRow.YouTubeRow)
            }
            is YouTubeResults.Suggestions ->
                youTubeResults.texts.mapTo(this) { ListRow.SuggestionRow("suggestion:$it", it) }
            is YouTubeResults.Songs ->
                youTubeResults.songs.mapTo(this) { ListRow.FoundSongRow("youtube:${it.song.videoId}", it) }
            YouTubeResults.Searching, YouTubeResults.Failed -> Unit
        }
    } else if (openFolder != null) {
        add(ListRow.Title("title:$openFolder", openFolder.title))
        val folderSongs = folders.getValue(openFolder)
        if (folderSongs.size > 1) add(ListRow.PlayFolderRow("play:$openFolder", openFolder, folderSongs.size))
        folderSongs.mapTo(this) { ListRow.SongRow("$openFolder:${it.videoId}", it) }
    } else {
        add(ListRow.Folders("folders", folders.filterValues(List<Song>::isNotEmpty)))
        if (songs?.isEmpty == true) add(ListRow.NoticeRow("notice", noSongsText))
        if (newVersion != null) add(ListRow.UpdateRow(newVersion))
        add(ListRow.ThemeRow)
        add(ListRow.VideoEffectRow)
        add(ListRow.ReportRow)
    }
}
