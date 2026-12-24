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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import kotlinx.coroutines.delay

private const val UPDATE_MILLISECONDS = 200L
private val LINE_HEIGHT = 4.dp
private val TRACK_COLOR = Color.Black.copy(alpha = 0.4f)

@Composable
fun ProgressLine(player: Player, modifier: Modifier = Modifier) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(player) {
        while (true) {
            progress = playedPart(player.currentPosition, player.duration)
            delay(UPDATE_MILLISECONDS)
        }
    }

    val lineColor = LocalKaraokeColors.current.selected
    Canvas(modifier = modifier.fillMaxWidth().height(LINE_HEIGHT)) {
        drawRect(TRACK_COLOR)
        drawRect(lineColor, size = size.copy(width = size.width * progress))
    }
}

/** Пока песня загружается, её длительность неизвестна и отрицательна. */
private fun playedPart(position: Long, duration: Long): Float =
    if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
