/** Корпус японского телевизора 80-х вокруг старых клипов: слева экран, справа панель с кнопками и динамиком. */
package app.karaoketv.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme

/** Рисунок сделан в этих координатах и растягивается на весь экран. */
private val PICTURE_SIZE = Size(960f, 540f)
private val PLASTIC = Color(0xFFC93528)
private val PLASTIC_LIGHT = Color(0xFFDB5140)
private val PLASTIC_SHADE = Color(0xFF8F211C)
private val PANEL = Color(0xFF10294F)
private val PANEL_SHADE = Color(0xFF071328)
private val BUTTON = Color(0xFFE8E3D1)
private val BUTTON_SHADE = Color(0xFFA9A491)
private val POINTER = Color(0xFFFFD23F)
private const val EDGE = 5f
private const val MARK_COUNT = 9
private const val BUTTON_HEIGHT = 26f
private const val GRILLE_STEP = 10

/** [screen] — отступы, при которых видео точно ложится в экран [glass]. */
enum class Television(
    val screen: PaddingValues,
    val glass: Rect,
    val glassCorner: Float,
    val panel: Rect,
    val panelMargin: Float,
) {
    /** Для клипов 4:3, квадратных и вертикальных. */
    CLASSIC(
        screen = PaddingValues(start = 44.dp, top = 20.dp, end = 268.dp, bottom = 34.dp),
        glass = Rect(30f, 9f, 706f, 517f),
        glassCorner = 34f,
        panel = Rect(744f, 14f, 926f, 512f),
        panelMargin = 18f,
    ),

    /** Для широкого видео с чёрными полями: слова бывают шире картинки, поэтому в экран входит весь кадр. */
    WIDE(
        screen = PaddingValues(start = 24.dp, top = 33.dp, end = 148.dp, bottom = 64.dp),
        glass = Rect(20f, 24f, 816f, 486f),
        glassCorner = 20f,
        panel = Rect(838f, 24f, 941f, 486f),
        panelMargin = 12f,
    ),
}

@Composable
fun TelevisionBody(television: Television) {
    Box(modifier = Modifier.fillMaxSize().televisionBody(television)) {
        BasicText(
            text = APP_TITLE,
            style = MaterialTheme.typography.headlineSmall.copy(
                color = BUTTON,
                fontSize = 14.sp,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = television.panel.left.dp, bottom = (PICTURE_SIZE.height - television.panel.bottom + 14f).dp)
                .width(television.panel.width.dp),
        )
    }
}

private fun Modifier.televisionBody(television: Television): Modifier = drawWithCache {
    val plastic = Brush.verticalGradient(
        0f to PLASTIC_LIGHT,
        0.06f to PLASTIC,
        0.92f to PLASTIC,
        1f to PLASTIC_SHADE,
        endY = PICTURE_SIZE.height,
    )
    val panel = television.panel
    val controls = Rect(
        left = panel.left + television.panelMargin,
        top = panel.top + 20f,
        right = panel.right - television.panelMargin,
        bottom = panel.bottom - 50f,
    )
    onDrawBehind {
        scale(size.width / PICTURE_SIZE.width, size.height / PICTURE_SIZE.height, pivot = Offset.Zero) {
            drawRect(plastic, size = PICTURE_SIZE)
            drawBox(PLASTIC_SHADE, television.glass.inflate(EDGE), corner = television.glassCorner + EDGE)
            drawBox(Color.Black, television.glass, corner = television.glassCorner)
            drawBox(PLASTIC_SHADE, panel.inflate(EDGE), corner = 16f)
            drawBox(PANEL, panel, corner = 12f)
            drawTuner(controls)
            drawButtons(controls)
            drawGrille(controls)
        }
    }
}

private fun DrawScope.drawTuner(controls: Rect) {
    drawBox(PANEL_SHADE, Rect(controls.topLeft, Size(controls.width, 50f)), corner = 6f)
    val step = controls.width / (MARK_COUNT + 1)
    for (mark in 1..MARK_COUNT) {
        val top = Offset(controls.left + mark * step, controls.top + 10f)
        val height = if (mark % 4 == 1) 18f else 10f
        drawLine(BUTTON, top, top + Offset(0f, height), strokeWidth = 2f)
    }
    val pointer = Offset(controls.left + step * 6.5f - 2.5f, controls.top + 6f)
    drawBox(POINTER, Rect(pointer, Size(5f, 38f)), corner = 2f)
}

private fun DrawScope.drawButtons(controls: Rect) {
    val gap = controls.width * 0.055f
    val button = Size((controls.width - gap) / 2, BUTTON_HEIGHT)
    for (row in 0..3) {
        for (column in 0..1) {
            val corner = Offset(controls.left + column * (button.width + gap), controls.top + 70f + row * 38f)
            drawBox(BUTTON_SHADE, Rect(corner + Offset(0f, 4f), button), corner = 5f)
            drawBox(BUTTON, Rect(corner, button), corner = 5f)
        }
    }
}

private fun DrawScope.drawGrille(controls: Rect) {
    for (y in (controls.top + 246f).toInt()..controls.bottom.toInt() step GRILLE_STEP) {
        drawLine(
            PANEL_SHADE,
            Offset(controls.left + 3f, y.toFloat()),
            Offset(controls.right - 3f, y.toFloat()),
            strokeWidth = 5f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawBox(color: Color, box: Rect, corner: Float) =
    drawRoundRect(color, box.topLeft, box.size, CornerRadius(corner))
