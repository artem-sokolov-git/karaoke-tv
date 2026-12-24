/** Папки песен и карточка папки с обложкой из картинок. */
package app.karaoketv.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import app.karaoketv.R
import coil3.compose.AsyncImage

private val COVER_SIZE = 136.dp
private val CARD_PADDING = 8.dp
private const val COVER_SIDE = 2

enum class SongFolder(@StringRes val title: Int) {
    RECENT(R.string.recent_songs),
    FAVORITE(R.string.favorite_songs),
}

@Composable
fun FolderCard(
    title: String,
    details: String,
    pictureUrls: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val colors = LocalKaraokeColors.current
    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(CORNER_RADIUS)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = colors.paper,
            contentColor = colors.ink,
            focusedContainerColor = colors.selected,
            focusedContentColor = colors.ink,
            pressedContainerColor = colors.selected,
            pressedContentColor = colors.ink,
        ),
        modifier = modifier.liftedWhenSelected().width(COVER_SIZE + CARD_PADDING * 2),
    ) {
        Column(modifier = Modifier.padding(CARD_PADDING)) {
            FolderCover(pictureUrls)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = details,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** Четыре картинки квадратом, а если их меньше — одна на всю обложку. */
@Composable
private fun FolderCover(pictureUrls: List<String>) {
    val side = if (pictureUrls.size >= COVER_SIDE * COVER_SIDE) COVER_SIDE else 1
    Column(
        modifier = Modifier
            .size(COVER_SIZE)
            .clip(RoundedCornerShape(CORNER_RADIUS))
            .background(LocalKaraokeColors.current.sky),
    ) {
        pictureUrls.take(side * side).chunked(side).forEach { rowUrls ->
            Row(modifier = Modifier.weight(1f)) {
                rowUrls.forEach { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    )
                }
            }
        }
    }
}
