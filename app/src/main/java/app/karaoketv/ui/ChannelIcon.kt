/** Картинки строк списка: канал, песня, действие. Пока картинки канала нет, видна первая буква названия. */
package app.karaoketv.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.R
import app.karaoketv.storage.Channel
import app.karaoketv.storage.Song
import coil3.compose.AsyncImage

private val ICON_SIZE = 40.dp
private val ACTION_SIZE = 24.dp
private val LABEL_SIZE = 24.dp
private val RECORD_COLOR = Color(0xFF0A1328)
private val RECORD_EDGE_COLOR = Color(0xFF6F86B5)
private val GROOVE_COLOR = Color(0xFF3A4A70)

/** [channel] равен null, если песня найдена на YouTube и её канал не добавлен: тогда видна картинка песни. */
@Composable
fun SongIcon(song: Song, channel: Channel?) {
    if (channel != null) ChannelIcon(channel.name, channel.avatarUrl) else ChannelIcon(song.name, song.pictureUrl)
}

@Composable
fun ActionIcon(@DrawableRes picture: Int) {
    val colors = LocalKaraokeColors.current
    Box(
        modifier = Modifier.size(ICON_SIZE).background(colors.paper, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(picture), contentDescription = null, tint = colors.ink, modifier = Modifier.size(ACTION_SIZE))
    }
}

/** Пластинка с картинкой канала вместо этикетки. */
@Composable
fun ChannelIcon(channelName: String, avatarUrl: String?) {
    Box(
        modifier = Modifier.size(ICON_SIZE).drawBehind { drawRecord() },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(LABEL_SIZE).clip(CircleShape).background(LocalKaraokeColors.current.cover),
            contentAlignment = Alignment.Center,
        ) {
            ChannelLabel(channelName, avatarUrl)
        }
    }
}

private fun DrawScope.drawRecord() {
    drawCircle(RECORD_COLOR)
    drawCircle(RECORD_EDGE_COLOR, radius = size.minDimension / 2 - 1.dp.toPx(), style = Stroke(1.5.dp.toPx()))
    drawCircle(GROOVE_COLOR, radius = size.minDimension * 0.38f, style = Stroke(1.dp.toPx()))
}

@Composable
private fun ChannelLabel(channelName: String, avatarUrl: String?) {
    Text(
        text = channelName.take(1).uppercase(),
        style = MaterialTheme.typography.titleSmall,
        color = Color.White,
    )
    if (avatarUrl != null) {
        AsyncImage(
            model = avatarUrl,
            contentDescription = channelName,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}
