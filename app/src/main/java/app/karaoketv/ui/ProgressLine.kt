/** Цветная линия внизу экрана: какая часть песни уже прошла. */
package app.karaoketv.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import kotlinx.coroutines.delay

private const val UPDATE_MILLISECONDS = 200L
private val LINE_HEIGHT = 14.dp
private val MARKER_WIDTH = 6.dp

@Composable
fun ProgressLine(player: Player, modifier: Modifier = Modifier) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(player) {
        while (true) {
            progress = playedPart(player.currentPosition, player.duration)
            delay(UPDATE_MILLISECONDS)
        }
    }

    val colors = LocalKaraokeColors.current
    Canvas(modifier = modifier.fillMaxWidth().height(LINE_HEIGHT)) {
        val markerWidth = MARKER_WIDTH.toPx()
        val markerLeft = (size.width - markerWidth) * progress
        drawRect(colors.ink)
        drawRect(colors.selected, size = size.copy(width = markerLeft))
        drawRect(colors.cover, topLeft = Offset(markerLeft, 0f), size = size.copy(width = markerWidth))
    }
}

/** Пока песня загружается, её длительность неизвестна и отрицательна. */
private fun playedPart(position: Long, duration: Long): Float =
    if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
