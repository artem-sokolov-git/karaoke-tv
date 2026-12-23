/** Сердечко у избранной песни. */
package app.karaoketv.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import app.karaoketv.R

@Composable
fun FavoriteIcon() {
    Icon(
        painter = painterResource(R.drawable.favorite),
        contentDescription = stringResource(R.string.favorite),
        modifier = Modifier.size(20.dp),
    )
}
