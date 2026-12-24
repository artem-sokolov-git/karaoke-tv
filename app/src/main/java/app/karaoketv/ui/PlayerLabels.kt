/** Плашки поверх видео: название песни, тональность, скорость. */
package app.karaoketv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.R
import app.karaoketv.player.ORIGINAL_SPEED_PERCENT

private val LABEL_HEIGHT = 40.dp
private val SONG_WIDTH = 400.dp
private val SONG_EDGE_WIDTH = 12.dp
private const val SONG_LINES = 2

/** Изменённая тональность или скорость выделена цветом. */
@Composable
fun TuningLabels(semitones: Int, speedPercent: Int, isFavorite: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalKaraokeColors.current
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isFavorite) Label(contentColor = colors.cover) { FavoriteIcon() }
        ValueLabel(
            name = stringResource(R.string.tuning_pitch),
            value = formatSemitones(semitones),
            isChanged = semitones != 0,
        )
        ValueLabel(
            name = stringResource(R.string.tuning_speed),
            value = stringResource(R.string.speed_percent, speedPercent),
            isChanged = speedPercent != ORIGINAL_SPEED_PERCENT,
        )
    }
}

@Composable
private fun ValueLabel(name: String, value: String, isChanged: Boolean) {
    val colors = LocalKaraokeColors.current
    Label(
        containerColor = if (isChanged) colors.cover else colors.paper,
        contentColor = if (isChanged) Color.White else colors.ink,
    ) {
        Text(name, style = MaterialTheme.typography.titleSmall)
        Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 19.sp, lineHeight = 24.sp))
    }
}

@Composable
private fun Label(
    contentColor: Color,
    containerColor: Color = LocalKaraokeColors.current.paper,
    content: @Composable RowScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Row(
            modifier = Modifier
                .hardShadow(LocalKaraokeColors.current.ink)
                .background(containerColor)
                .height(LABEL_HEIGHT)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
fun SongLabel(title: String, details: String?, modifier: Modifier = Modifier) {
    val colors = LocalKaraokeColors.current
    Box(
        modifier = modifier
            .width(SONG_WIDTH)
            .hardShadow(colors.ink)
            .background(colors.paper)
            .drawBehind { drawRect(colors.cover, size = size.copy(width = SONG_EDGE_WIDTH.toPx())) }
            .padding(start = SONG_EDGE_WIDTH + 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                maxLines = SONG_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            if (details != null) Text(details, style = MaterialTheme.typography.bodyMedium, color = colors.ink)
        }
    }
}

private fun formatSemitones(semitones: Int): String = when {
    semitones > 0 -> "+$semitones"
    semitones < 0 -> "−${-semitones}"
    else -> "0"
}
