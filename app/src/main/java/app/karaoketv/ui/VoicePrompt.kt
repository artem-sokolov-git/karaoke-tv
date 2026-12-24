/** Что видно на месте списка, пока приложение слушает: микрофон в расходящихся кругах. */
package app.karaoketv.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.R

private val CIRCLES_SIZE = 362.dp
private val MICROPHONE_SIZE = 200.dp
private val RING_WIDTH = 10.dp

/** Радиус круга в долях картинки и его яркость: чем дальше от микрофона, тем слабее. */
private val RINGS = listOf(0.98f to 0.12f, 0.78f to 0.28f, 0.58f to 0.5f)

@Composable
fun VoicePrompt(modifier: Modifier = Modifier) {
    val colors = LocalKaraokeColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
    ) {
        Box(
            modifier = Modifier.size(CIRCLES_SIZE).drawBehind {
                RINGS.forEach { (part, brightness) ->
                    drawCircle(
                        color = lerp(colors.depth, colors.haze, brightness),
                        radius = size.minDimension / 2 * part - RING_WIDTH.toPx() / 2,
                        style = Stroke(RING_WIDTH.toPx()),
                    )
                }
            },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.stage_microphone),
                contentDescription = null,
                modifier = Modifier.size(MICROPHONE_SIZE),
            )
        }
        Text(
            text = stringResource(R.string.voice_prompt),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
        )
    }
}
