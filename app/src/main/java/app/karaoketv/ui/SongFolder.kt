/** Папки песен и карточка папки: конверт пластинки с рисованной обложкой. */
package app.karaoketv.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import app.karaoketv.R

private val CARD_PADDING = 8.dp

/** [caption] — японская подпись на красной полосе. */
enum class SongFolder(@StringRes val title: Int, @DrawableRes val cover: Int, val caption: String) {
    RECENT(R.string.recent_songs, R.drawable.cover_recent, "さいきんの歌"),
    FAVORITE(R.string.favorite_songs, R.drawable.cover_favorite, "十八番"),
}

@Composable
fun FolderCard(
    title: String,
    details: String,
    @DrawableRes cover: Int,
    width: Dp,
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
        modifier = modifier.liftedWhenSelected(hasRestingShadow = true).width(width),
    ) {
        Column(modifier = Modifier.padding(CARD_PADDING)) {
            Image(
                painter = painterResource(cover),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            )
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
