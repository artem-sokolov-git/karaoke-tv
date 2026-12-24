/** Карточка поверх экрана песни: почему она не играет и что делать. */
package app.karaoketv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.R

private val CARD_WIDTH = 580.dp
private val BORDER_WIDTH = 4.dp
private val SHADOW_OFFSET = 9.dp
private val RECORD_SIZE = 150.dp
private val GROOVES = listOf(0.76f)

/** [code] — техническое название ошибки. [isNextSongComing] — следующая песня включится без нажатий. */
@Composable
fun ProblemCard(message: String, code: String, isNextSongComing: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalKaraokeColors.current
    CompositionLocalProvider(LocalContentColor provides colors.ink) {
        Column(
            modifier = modifier
                .width(CARD_WIDTH)
                .hardShadow(colors.cover, SHADOW_OFFSET)
                .background(colors.paper)
                .border(BORDER_WIDTH, colors.ink)
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Record(GROOVES, Modifier.size(RECORD_SIZE), crackColor = colors.paper)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(message, style = MaterialTheme.typography.headlineSmall)
                    Column {
                        if (isNextSongComing) {
                            Text(stringResource(R.string.problem_next_song), style = MaterialTheme.typography.bodyLarge)
                        }
                        Text(code, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Text(
                text = stringResource(R.string.problem_report),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.selected, RoundedCornerShape(CORNER_RADIUS))
                    .padding(vertical = 12.dp),
            )
        }
    }
}
