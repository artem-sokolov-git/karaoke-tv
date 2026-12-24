/** Как выглядит выбранное пультом: приподнято и отбрасывает жёсткую цветную тень. */
package app.karaoketv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

private val SHADOW_OFFSET = 4.dp
private val LIFT = 2.dp

@Composable
fun Modifier.liftedWhenSelected(): Modifier {
    var isSelected by remember { mutableStateOf(false) }
    val shadowColor = LocalKaraokeColors.current.cover
    return this
        .onFocusChanged { isSelected = it.hasFocus }
        .drawBehind {
            if (!isSelected) return@drawBehind
            drawRoundRect(
                color = shadowColor,
                topLeft = Offset(SHADOW_OFFSET.toPx(), SHADOW_OFFSET.toPx()),
                size = size,
                cornerRadius = CornerRadius(CORNER_RADIUS.toPx()),
            )
        }
        .graphicsLayer {
            val shift = if (isSelected) -LIFT.toPx() else 0f
            translationX = shift
            translationY = shift
        }
}
