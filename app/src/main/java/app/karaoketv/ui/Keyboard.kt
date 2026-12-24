/** Клавиатура для имени канала и общая для клавиатур клавиша. */
package app.karaoketv.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import app.karaoketv.R

private const val RUSSIAN_KEYS = "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯЁ-_."
private const val LATIN_KEYS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-_."
private const val KEYS_IN_ROW = 6
private val KEY_SIZE = 44.dp
val KEY_SPACING = 6.dp
private val BORDER_WIDTH = 3.dp
private val ICON_SIZE = 20.dp
private val WIDE_KEY_WIDTH = KEY_SIZE * 2 + KEY_SPACING
val KEYBOARD_WIDTH = KEY_SIZE * KEYS_IN_ROW + KEY_SPACING * (KEYS_IN_ROW - 1)

/** YouTube нужно точное имя канала, поэтому каждая буква на своей клавише, и есть знаки. */
@Composable
fun ChannelKeyboard(
    firstKeyFocus: FocusRequester,
    onLetter: (Char) -> Unit,
    onErase: () -> Unit,
    onClear: () -> Unit,
) {
    var isLatin by rememberSaveable { mutableStateOf(true) }
    val keys = if (isLatin) LATIN_KEYS else RUSSIAN_KEYS

    Column(verticalArrangement = Arrangement.spacedBy(KEY_SPACING)) {
        keys.chunked(KEYS_IN_ROW).forEachIndexed { rowIndex, rowKeys ->
            Row(horizontalArrangement = Arrangement.spacedBy(KEY_SPACING)) {
                rowKeys.forEachIndexed { keyIndex, letter ->
                    val isFirst = rowIndex == 0 && keyIndex == 0
                    KeyboardKey(
                        text = letter.toString(),
                        width = KEY_SIZE,
                        modifier = if (isFirst) Modifier.focusRequester(firstKeyFocus) else Modifier,
                        onClick = { onLetter(letter) },
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(KEY_SPACING)) {
            KeyboardKey(
                text = stringResource(if (isLatin) R.string.key_russian else R.string.key_latin_and_digits),
                width = WIDE_KEY_WIDTH,
                containerColor = LocalKaraokeColors.current.haze,
                onClick = { isLatin = !isLatin },
            )
            KeyboardKey(
                text = stringResource(R.string.key_space),
                width = WIDE_KEY_WIDTH,
                containerColor = LocalKaraokeColors.current.haze,
                onClick = { onLetter(' ') },
            )
            KeyboardKey(
                text = stringResource(R.string.key_erase),
                width = WIDE_KEY_WIDTH,
                containerColor = LocalKaraokeColors.current.haze,
                onLongClick = onClear,
                onClick = onErase,
            )
        }
    }
}

/** Служебные клавиши и голос отличаются от букв цветом [containerColor]. */
@Composable
fun KeyboardKey(
    text: String,
    width: Dp,
    modifier: Modifier = Modifier,
    height: Dp = KEY_SIZE,
    containerColor: Color = LocalKaraokeColors.current.paper,
    contentColor: Color = LocalKaraokeColors.current.ink,
    @DrawableRes icon: Int? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val colors = LocalKaraokeColors.current
    val border = Border(BorderStroke(BORDER_WIDTH, colors.ink), shape = RoundedCornerShape(CORNER_RADIUS))
    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(CORNER_RADIUS)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        border = ClickableSurfaceDefaults.border(border = border, focusedBorder = border, pressedBorder = border),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = containerColor,
            contentColor = contentColor,
            focusedContainerColor = colors.selected,
            focusedContentColor = colors.ink,
            pressedContainerColor = colors.selected,
            pressedContentColor = colors.ink,
        ),
        modifier = modifier.liftedWhenSelected().width(width).height(height),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(ICON_SIZE))
            }
            Text(text, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
    }
}
