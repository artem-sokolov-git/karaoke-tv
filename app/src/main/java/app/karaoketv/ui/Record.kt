/** Рисунок виниловой пластинки, целой и расколотой. */
package app.karaoketv.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private val RECORD_COLOR = Color(0xFF0A1328)
private val EDGE_COLOR = Color(0xFF6F86B5)
private val GROOVE_COLOR = Color(0xFF3A4A70)
private const val LABEL_PART = 0.36f
private const val HOLE_PART = 0.05f
private const val CRACK_WIDTH_PART = 0.06f

/** Точки трещины в долях размера пластинки, сверху вниз. */
private val CRACK = listOf(
    Offset(0.5f, -0.03f),
    Offset(0.41f, 0.23f),
    Offset(0.56f, 0.39f),
    Offset(0.44f, 0.61f),
    Offset(0.55f, 0.79f),
    Offset(0.47f, 1.03f),
)

/** [crackColor] — цвет подложки, который виден сквозь трещину; null у целой пластинки. */
@Composable
fun Record(grooves: List<Float>, modifier: Modifier = Modifier, crackColor: Color? = null) {
    val colors = LocalKaraokeColors.current
    Canvas(modifier) {
        val radius = size.minDimension / 2
        drawRecord(grooves)
        drawCircle(colors.cover, radius * LABEL_PART)
        drawCircle(colors.selected, radius * HOLE_PART)
        if (crackColor != null) drawCrack(crackColor)
    }
}

/** [grooves] — радиусы дорожек в долях радиуса пластинки. */
fun DrawScope.drawRecord(grooves: List<Float>) {
    val radius = size.minDimension / 2
    drawCircle(RECORD_COLOR)
    drawCircle(EDGE_COLOR, radius - 1.dp.toPx(), style = Stroke(1.5.dp.toPx()))
    grooves.forEach { drawCircle(GROOVE_COLOR, radius * it, style = Stroke(1.dp.toPx())) }
}

private fun DrawScope.drawCrack(color: Color) {
    val path = Path().apply {
        CRACK.forEachIndexed { index, point ->
            val (x, y) = Offset(point.x * size.width, point.y * size.height)
            if (index == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
    drawPath(path, color, style = Stroke(size.minDimension * CRACK_WIDTH_PART))
}
