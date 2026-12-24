/** Корпус старого телевизора вокруг видео 4:3: слева экран, справа панель с ручками и динамиком. */
package app.karaoketv.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

/** Отступы, при которых видео 4:3 точно ложится в экран телевизора. */
val TELEVISION_SCREEN = PaddingValues(start = 44.dp, top = 20.dp, end = 268.dp, bottom = 34.dp)

/** Рисунок сделан в этих координатах и растягивается на весь экран. */
private val PICTURE_SIZE = Size(960f, 540f)
private val WOOD = Color(0xFF6B3B26)
private val WOOD_GRAIN = Color(0xFF5C311F)
private val PANEL = Color(0xFF1B2136)
private val GRILLE = Color(0xFF0C1020)
private val KNOB = Color(0xFFE9E2D0)
private val KNOB_EDGE = Color(0xFF9A927F)
private const val GRAIN_STEP = 18
private const val GRILLE_STEP = 14
private const val KNOB_RADIUS = 34f

fun Modifier.televisionBody(): Modifier = drawBehind {
    scale(size.width / PICTURE_SIZE.width, size.height / PICTURE_SIZE.height, pivot = Offset.Zero) {
        drawRect(WOOD, size = PICTURE_SIZE)
        for (y in GRAIN_STEP / 2 until PICTURE_SIZE.height.toInt() step GRAIN_STEP) {
            drawLine(WOOD_GRAIN, Offset(0f, y.toFloat()), Offset(PICTURE_SIZE.width, y.toFloat()), strokeWidth = 3f)
        }
        drawRoundRect(Color.Black, Offset(30f, 8f), Size(676f, 510f), CornerRadius(34f))
        drawRoundRect(PANEL, Offset(724f, 8f), Size(222f, 510f), CornerRadius(18f))
        drawKnob(Offset(785f, 190f), angle = -40f)
        drawKnob(Offset(885f, 190f), angle = 25f)
        for (y in 270..480 step GRILLE_STEP) {
            drawLine(GRILLE, Offset(752f, y.toFloat()), Offset(918f, y.toFloat()), strokeWidth = 6f, StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawKnob(center: Offset, angle: Float) {
    drawCircle(KNOB_EDGE, KNOB_RADIUS + 5f, center)
    drawCircle(KNOB, KNOB_RADIUS, center)
    rotate(angle, center) {
        drawLine(PANEL, center, center - Offset(0f, KNOB_RADIUS - 6f), strokeWidth = 6f, StrokeCap.Round)
    }
}
