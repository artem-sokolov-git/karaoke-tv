/** Оформление в духе японских пластинок 80-х: вечерние и дневные цвета, шрифты. */
package app.karaoketv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme
import app.karaoketv.R
import app.karaoketv.storage.ColorTheme

val CORNER_RADIUS = 6.dp

/**
 * [selected] — только то, что выбрано пультом; [cover] — его тень и голос.
 * [paper] — клавиши и карточки, [haze] — служебные клавиши, [ink] — текст и контуры на них.
 * [depth] — фон списков, остальное рисует пейзаж. [sun] — закат, днём его нет.
 * [onPool] — текст поверх бассейна.
 */
class KaraokeColors(
    val sky: Color,
    val skyTop: Color,
    val depth: Color,
    val pool: Color,
    val foam: Color,
    val sea: Color,
    val sand: Color,
    val cloud: Color,
    val palm: Color,
    val sun: Color?,
    val onPool: Color,
    val paper: Color,
    val haze: Color,
    val cover: Color,
    val selected: Color = Color(0xFFFFD23F),
    val ink: Color = Color(0xFF14264D),
    val listTitle: Color = Color(0xFFCFEAF6),
)

private val EVENING_COLORS = KaraokeColors(
    sky = Color(0xFF1F4A7D),
    skyTop = Color(0xFF10294F),
    depth = Color(0xFF0F2A50),
    pool = Color(0xFF17727F),
    foam = Color(0xFF6CC9C6),
    sea = Color(0xFF0E2F57),
    sand = Color(0xFF4A4560),
    cloud = Color(0xFFE8825C),
    palm = Color(0xFF0A1E3B),
    sun = Color(0xFFF0704A),
    onPool = Color.White,
    paper = Color(0xFFE4E8EE),
    haze = Color(0xFFA9C3D6),
    cover = Color(0xFFC93527),
)

private val DAY_COLORS = KaraokeColors(
    sky = Color(0xFF35B1E1),
    skyTop = Color(0xFF1C93CC),
    depth = Color(0xFF125A94),
    pool = Color(0xFF2CC5C4),
    foam = Color(0xFFD9FBF4),
    sea = Color(0xFF1467A8),
    sand = Color(0xFFF7EBDD),
    cloud = Color.White,
    palm = Color(0xFF0E5C63),
    sun = null,
    onPool = Color(0xFF14264D),
    paper = Color.White,
    haze = Color(0xFFCFEAF6),
    cover = Color(0xFFD13A2A),
)

val LocalKaraokeColors = staticCompositionLocalOf { EVENING_COLORS }

private val HEADLINE_FONT = FontFamily(Font(R.font.dela_gothic))

private val TEXT_FONT = FontFamily(
    Font(R.font.rounded_bold, FontWeight.Bold),
    Font(R.font.rounded_extra_bold, FontWeight.ExtraBold),
)

private val TYPOGRAPHY = Typography().run {
    copy(
        headlineMedium = headlineMedium.copy(fontFamily = HEADLINE_FONT),
        headlineSmall = headlineSmall.copy(fontFamily = HEADLINE_FONT),
        titleMedium = titleMedium.inTextFont(FontWeight.ExtraBold),
        titleSmall = titleSmall.inTextFont(FontWeight.ExtraBold),
        bodyLarge = bodyLarge.inTextFont(FontWeight.Bold),
        bodyMedium = bodyMedium.inTextFont(FontWeight.Bold),
        bodySmall = bodySmall.inTextFont(FontWeight.Bold),
    )
}

private fun TextStyle.inTextFont(weight: FontWeight) = copy(fontFamily = TEXT_FONT, fontWeight = weight)

@Composable
fun KaraokeTheme(theme: ColorTheme, content: @Composable () -> Unit) {
    val colors = when (theme) {
        ColorTheme.EVENING -> EVENING_COLORS
        ColorTheme.DAY -> DAY_COLORS
    }
    CompositionLocalProvider(LocalKaraokeColors provides colors) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                surface = colors.depth,
                onSurface = Color.White,
                onSurfaceVariant = colors.listTitle,
            ),
            typography = TYPOGRAPHY,
            content = content,
        )
    }
}
