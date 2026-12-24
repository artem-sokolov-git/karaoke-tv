/** Пейзаж главного экрана: небо, море, бассейн и пальма. Вечером за морем садится солнце. */
package app.karaoketv.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser

/** Рисунок сделан в этих координатах и растягивается на весь экран. */
private val PICTURE_SIZE = Size(960f, 540f)
private const val SKY_TOP_HEIGHT = 120f
private const val SEA_TOP = 350f
private const val SHORE_TOP = 392f
private const val SUN_RADIUS = 120f
private const val SUN_X = 700f
private const val FOAM_WIDTH = 5f
private const val PALM_SCALE = 1.55f
private val PALM_TOP = Offset(918f, 150f)
private val LEAF_ANGLES = listOf(-150f, -115f, -75f, -35f, 0f, 30f, 160f, 190f)

private const val CLOUD = "M560 110q20-34 58-22q18-34 60-16q40-10 48 22q34 0 34 22H548q0-6 12-6Z"
private const val POOL = "M430 420H960V540H370Z"
private const val PALM_TRUNK = "M-3 0Q6 70-6 160L5 160Q14 70 4 0Z"
private const val PALM_LEAF = "M0 0Q28-26 66-4Q34-10 0 0Z"

private class LandscapePaths {
    val cloud = path(CLOUD)
    val pool = path(POOL)
    val palmTrunk = path(PALM_TRUNK)
    val palmLeaf = path(PALM_LEAF)

    private fun path(data: String): Path = PathParser().parsePathString(data).toPath()
}

fun Modifier.landscapeBackground(colors: KaraokeColors): Modifier = drawWithCache {
    val paths = LandscapePaths()
    onDrawBehind {
        scale(size.width / PICTURE_SIZE.width, size.height / PICTURE_SIZE.height, pivot = Offset.Zero) {
            drawLandscape(colors, paths)
        }
    }
}

private fun DrawScope.drawLandscape(colors: KaraokeColors, paths: LandscapePaths) {
    val width = PICTURE_SIZE.width
    drawRect(colors.sky, size = PICTURE_SIZE)
    drawRect(colors.skyTop, size = Size(width, SKY_TOP_HEIGHT))
    if (colors.sun != null) drawCircle(colors.sun, radius = SUN_RADIUS, center = Offset(SUN_X, SEA_TOP))
    drawPath(paths.cloud, colors.cloud)
    drawRect(colors.sea, topLeft = Offset(0f, SEA_TOP), size = Size(width, SHORE_TOP - SEA_TOP))
    drawRect(colors.sand, topLeft = Offset(0f, SHORE_TOP), size = Size(width, PICTURE_SIZE.height - SHORE_TOP))
    drawPath(paths.pool, colors.pool)
    drawLine(colors.foam, Offset(470f, 530f), Offset(620f, 530f), FOAM_WIDTH, StrokeCap.Round)
    drawLine(colors.foam, Offset(700f, 526f), Offset(870f, 526f), FOAM_WIDTH, StrokeCap.Round)
    withTransform({
        translate(PALM_TOP.x, PALM_TOP.y)
        scale(PALM_SCALE, PALM_SCALE, pivot = Offset.Zero)
    }) {
        drawPath(paths.palmTrunk, colors.palm)
        LEAF_ANGLES.forEach { angle ->
            rotate(angle, pivot = Offset.Zero) { drawPath(paths.palmLeaf, colors.palm) }
        }
    }
}
