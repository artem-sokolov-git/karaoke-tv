/** Плашка поверх песни: что делают кнопки пульта. */
package app.karaoketv.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
    Row(
        modifier = modifier
            .padding(horizontal = 48.dp, vertical = 27.dp)
            .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        REMOTE_KEYS.forEach {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(it.key), style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(
                    text = stringResource(it.action),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                )
            }
        }
    }
}
