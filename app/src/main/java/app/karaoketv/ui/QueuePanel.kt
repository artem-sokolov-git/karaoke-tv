/** Очередь песен и её список поверх видео. */
package app.karaoketv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.karaoketv.R
import app.karaoketv.storage.Channel
import app.karaoketv.storage.Song

private val PANEL_WIDTH = 480.dp
private val EDGE_WIDTH = 8.dp
private const val SONGS_ABOVE_CURRENT = 2

data class SongQueue(val songs: List<Song>, val position: Int = 0) {
    val current: Song get() = songs[position]
    val hasNext: Boolean get() = position < songs.lastIndex
}

@Composable
fun QueuePanel(
    queue: SongQueue,
    channelsByUrl: Map<String, Channel>,
    onSongSelected: (position: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentSongFocus = remember { FocusRequester() }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (queue.position - SONGS_ABOVE_CURRENT).coerceAtLeast(0),
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(PANEL_WIDTH)
            .background(LocalKaraokeColors.current.selected)
            .padding(start = EDGE_WIDTH)
            .background(LocalKaraokeColors.current.depth)
            .padding(start = 12.dp, end = 40.dp, top = 27.dp),
    ) {
        ListTitle(stringResource(R.string.song_queue, queue.position + 1, queue.songs.size))
        LazyColumn(
            state = listState,
            modifier = Modifier.focusGroup(),
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 27.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            itemsIndexed(queue.songs, key = { _, song -> song.videoId }) { index, song ->
                val isCurrent = index == queue.position
                TwoLineRow(
                    title = song.name,
                    details = if (isCurrent) stringResource(R.string.now_playing) else null,
                    onClick = { onSongSelected(index) },
                    modifier = if (isCurrent) Modifier.focusRequester(currentSongFocus) else Modifier,
                    icon = { SongIcon(song, channelsByUrl[song.channelUrl]) },
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        currentSongFocus.requestFocus()
    }
}
