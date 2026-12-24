/** Экран до начала песни: конверт с пластинкой у бассейна и название. */
package app.karaoketv.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.R

private val SLEEVE_SIZE = 300.dp
private val SLEEVE_PADDING = 10.dp
private val SLEEVE_SHIFT = (-60).dp
private val RECORD_SHIFT = 50.dp
private val GROOVES = listOf(0.9f, 0.78f, 0.66f, 0.54f)
private val TEXT_WIDTH = 600.dp
private const val POOL_TOP = 0.74f
private const val TITLE_LINES = 2
private val FOAM_WIDTH = 5.dp

/** Начало полосы пены и её длина в долях экрана. */
private val FOAM = listOf(
    Offset(0.07f, 0.81f) to 0.1f,
    Offset(0.04f, 0.94f) to 0.09f,
    Offset(0.86f, 0.8f) to 0.08f,
    Offset(0.84f, 0.93f) to 0.11f,
)

fun Modifier.poolsideBackground(colors: KaraokeColors): Modifier = drawBehind {
    drawRect(colors.depth)
    drawRect(colors.pool, topLeft = Offset(0f, size.height * POOL_TOP))
    FOAM.forEach { (start, length) ->
        val left = Offset(size.width * start.x, size.height * start.y)
        drawLine(colors.foam, left, left + Offset(size.width * length, 0f), FOAM_WIDTH.toPx(), StrokeCap.Round)
    }
}

@Composable
fun SongLoading(title: String, details: String?) {
    val colors = LocalKaraokeColors.current
    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.align(Alignment.TopCenter).padding(top = 80.dp)) {
            Record(GROOVES, Modifier.offset(x = RECORD_SHIFT).size(SLEEVE_SIZE))
            Image(
                painter = painterResource(R.drawable.cover_recent),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = SLEEVE_SHIFT)
                    .size(SLEEVE_SIZE)
                    .hardShadow(colors.ink)
                    .background(colors.paper)
                    .padding(SLEEVE_PADDING),
            )
        }
        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 410.dp).width(TEXT_WIDTH),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onPool,
                textAlign = TextAlign.Center,
                maxLines = TITLE_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            if (details != null) {
                Text(
                    text = details,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onPool,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
