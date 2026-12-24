/** Вступление: как пользоваться приложением, по одной теме на страницу. */
package app.karaoketv.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.R

private val LABEL_WIDTH = 240.dp
private val BUTTON_WIDTH = 200.dp

/** [label] — кнопка пульта или место на экране, о котором говорит [text]. */
private class Tip(@StringRes val label: Int, @StringRes val text: Int)

private class GuidePage(@StringRes val title: Int, val tips: List<Tip>)

private val PAGES = listOf(
    GuidePage(
        R.string.guide_channels,
        listOf(
            Tip(R.string.guide_channels_choose, R.string.guide_channels_choose_text),
            Tip(R.string.guide_channels_link, R.string.guide_channels_link_text),
            Tip(R.string.guide_channels_later, R.string.guide_channels_later_text),
        ),
    ),
    GuidePage(
        R.string.guide_search,
        listOf(
            Tip(R.string.guide_search_letters, R.string.guide_search_letters_text),
            Tip(R.string.guide_search_voice, R.string.guide_search_voice_text),
            Tip(R.string.guide_search_youtube, R.string.guide_search_youtube_text),
        ),
    ),
    GuidePage(
        R.string.guide_player,
        listOf(
            Tip(R.string.guide_player_pitch, R.string.guide_player_pitch_text),
            Tip(R.string.guide_player_speed, R.string.guide_player_speed_text),
            Tip(R.string.guide_player_pause, R.string.guide_player_pause_text),
            Tip(R.string.guide_player_seek, R.string.guide_player_seek_text),
            Tip(R.string.guide_player_back, R.string.guide_player_back_text),
        ),
    ),
    GuidePage(
        R.string.guide_favorites,
        listOf(
            Tip(R.string.guide_favorites_add, R.string.guide_favorites_add_text),
            Tip(R.string.guide_favorites_play, R.string.guide_favorites_play_text),
            Tip(R.string.guide_favorites_queue, R.string.guide_favorites_queue_text),
        ),
    ),
)

/** Страницы листают OK и стрелки, «Назад» закрывает вступление. */
@Composable
fun GuideScreen(onClose: () -> Unit) {
    var pageIndex by remember { mutableIntStateOf(0) }
    val page = PAGES[pageIndex]
    val isLastPage = pageIndex == PAGES.lastIndex
    val buttonFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    // Единственная кнопка получает фокус ещё при смене экрана и не успевает это показать.
    LaunchedEffect(Unit) {
        withFrameNanos {}
        focusManager.clearFocus()
        buttonFocus.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                val step = when (event.key) {
                    Key.DirectionLeft -> -1
                    Key.DirectionRight -> 1
                    else -> return@onPreviewKeyEvent false
                }
                if (event.type == KeyEventType.KeyDown) pageIndex = (pageIndex + step).coerceIn(PAGES.indices)
                true
            }
            .padding(horizontal = 48.dp, vertical = 27.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.guide_page, pageIndex + 1, PAGES.size),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(stringResource(page.title), style = MaterialTheme.typography.headlineMedium)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            page.tips.forEach { TipRow(it) }
        }
        KeyboardKey(
            text = stringResource(if (isLastPage) R.string.guide_finish else R.string.guide_next),
            width = BUTTON_WIDTH,
            modifier = Modifier.focusRequester(buttonFocus),
            onClick = { if (isLastPage) onClose() else pageIndex++ },
        )
    }
}

@Composable
private fun TipRow(tip: Tip) {
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(LABEL_WIDTH)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(stringResource(tip.label), style = MaterialTheme.typography.titleMedium)
        }
        Text(stringResource(tip.text), style = MaterialTheme.typography.bodyLarge)
    }
}
