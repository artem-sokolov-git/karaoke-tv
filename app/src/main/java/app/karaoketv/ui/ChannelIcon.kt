/** Картинки строк списка: канал, песня, запуск папки. Пока картинки канала нет, видна первая буква названия. */
package app.karaoketv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

private val ICON_SIZE = 32.dp

/** [channel] равен null, если песня найдена на YouTube и её канал не добавлен: тогда видна картинка песни. */
@Composable
fun SongIcon(song: Song, channel: Channel?) {
    if (channel != null) ChannelIcon(channel.name, channel.avatarUrl) else ChannelIcon(song.name, song.pictureUrl)
}

@Composable
fun PlayIcon() {
    Icon(
        painter = painterResource(R.drawable.play),
        contentDescription = null,
        modifier = Modifier.size(ICON_SIZE),
    )
}

@Composable
fun ChannelIcon(channelName: String, avatarUrl: String?) {
    Box(
        modifier = Modifier
            .size(ICON_SIZE)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = channelName.take(1).uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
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
}
