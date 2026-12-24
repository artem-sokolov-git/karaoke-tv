/** Красная полоса у левого края, как бумажный поясок на японских пластинках: «караоке» и подпись экрана. */
package app.karaoketv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text

val COVER_STRIP_WIDTH = 72.dp
private val EDGE_WIDTH = 6.dp
private const val APP_TITLE = "カラオケ"
private const val VERTICAL_GLYPHS = "vert"

/** [caption] по-японски: это украшение, всё нужное написано на экране по-русски. */
@Composable
fun CoverStrip(caption: String) {
    val colors = LocalKaraokeColors.current
    Box(
        modifier = Modifier
            .width(COVER_STRIP_WIDTH)
            .fillMaxHeight()
            .background(colors.selected)
            .padding(end = EDGE_WIDTH)
            .background(colors.cover)
            .clearAndSetSemantics {},
    ) {
        VerticalText(
            text = APP_TITLE,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 40.sp, lineHeight = 46.sp),
            modifier = Modifier.padding(top = 24.dp),
        )
        VerticalText(
            text = caption,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, lineHeight = 21.sp),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
        )
    }
}

@Composable
private fun VerticalText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    Text(
        text = text.toList().joinToString("\n"),
        style = style.copy(fontFeatureSettings = VERTICAL_GLYPHS),
        color = Color.White,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}
