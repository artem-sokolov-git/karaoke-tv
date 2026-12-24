/** Красная полоса сверху: что делают кнопки пульта. */
package app.karaoketv.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.R

val REMOTE_HINT_HEIGHT = 84.dp
private val EDGE_WIDTH = 6.dp

private class RemoteKey(@StringRes val key: Int, @StringRes val action: Int)

private val REMOTE_KEYS = listOf(
    RemoteKey(R.string.remote_pitch, R.string.remote_pitch_action),
    RemoteKey(R.string.remote_speed, R.string.remote_speed_action),
    RemoteKey(R.string.remote_pause, R.string.remote_pause_action),
    RemoteKey(R.string.remote_favorite, R.string.remote_favorite_action),
    RemoteKey(R.string.remote_queue, R.string.remote_queue_action),
)

@Composable
fun RemoteHint(modifier: Modifier = Modifier) {
    val colors = LocalKaraokeColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(REMOTE_HINT_HEIGHT)
            .background(colors.selected)
            .padding(bottom = EDGE_WIDTH)
            .background(colors.cover)
            .padding(start = 48.dp, end = 48.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        REMOTE_KEYS.forEach {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(it.key),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                    modifier = Modifier
                        .background(colors.paper, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                )
                Text(stringResource(it.action), style = MaterialTheme.typography.titleSmall, color = Color.White)
            }
        }
    }
}
