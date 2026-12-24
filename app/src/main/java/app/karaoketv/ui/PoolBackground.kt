/** Фон экранов со списком: слева небо и бассейн, справа спокойная глубина под текстом. */
package app.karaoketv.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val SKY_TOP_HEIGHT = 96.dp
private val POOL_HEIGHT = 70.dp
private val FOAM_WIDTH = 5.dp

/** [width] — ширина пейзажа, остальное занимает список. */
fun Modifier.poolBackground(colors: KaraokeColors, width: Dp): Modifier = drawBehind {
    val landscape = Size(width.toPx(), size.height)
    val poolTop = size.height - POOL_HEIGHT.toPx()
    drawRect(colors.depth)
    drawRect(colors.sky, size = landscape)
    drawRect(colors.skyTop, size = landscape.copy(height = SKY_TOP_HEIGHT.toPx()))
    drawRect(colors.pool, topLeft = Offset(0f, poolTop), size = landscape.copy(height = POOL_HEIGHT.toPx()))
    listOf(
        Offset(0.23f, 0.5f) to 0.22f,
        Offset(0.58f, 0.75f) to 0.27f,
    ).forEach { (start, length) ->
        val left = Offset(landscape.width * start.x, poolTop + POOL_HEIGHT.toPx() * start.y)
        drawLine(
            color = colors.foam,
            start = left,
            end = left + Offset(landscape.width * length, 0f),
            strokeWidth = FOAM_WIDTH.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
