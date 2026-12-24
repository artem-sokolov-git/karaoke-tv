/** Жёсткие тени без размытия: у выбранного пультом, у карточек и плашек. */
package app.karaoketv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val SHADOW_OFFSET = 4.dp
private val WIDE_SHADOW_OFFSET = 7.dp
private val LIFT = 2.dp
private val CARD_BORDER_WIDTH = 4.dp

fun Modifier.hardShadow(color: Color, offset: Dp = SHADOW_OFFSET): Modifier = drawBehind {
    drawRect(color, topLeft = Offset(offset.toPx(), offset.toPx()), size = size)
}

/** Большая бумажная карточка с сообщением. */
fun Modifier.paperCard(colors: KaraokeColors): Modifier = this
    .hardShadow(colors.cover, WIDE_SHADOW_OFFSET)
    .background(colors.paper)
    .border(CARD_BORDER_WIDTH, colors.ink)

/** Выбранное пультом приподнято и отбрасывает цветную тень. [hasRestingShadow] — крупная карточка: тень есть всегда, а у выбранной она шире и цветная. */
@Composable
fun Modifier.liftedWhenSelected(hasRestingShadow: Boolean = false): Modifier {
    var isSelected by remember { mutableStateOf(false) }
    val colors = LocalKaraokeColors.current
    return this
        .onFocusChanged { isSelected = it.hasFocus }
        .drawBehind {
            if (!isSelected && !hasRestingShadow) return@drawBehind
            val offset = (if (isSelected && hasRestingShadow) WIDE_SHADOW_OFFSET else SHADOW_OFFSET).toPx()
            drawRoundRect(
                color = if (isSelected) colors.cover else colors.ink,
                topLeft = Offset(offset, offset),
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
