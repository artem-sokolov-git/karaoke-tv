/** Клавиатура для песен как на кнопочном телефоне: на одной клавише несколько букв. */
package app.karaoketv.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.karaoketv.R
import app.karaoketv.search.LATIN_GROUPS
import app.karaoketv.search.RUSSIAN_GROUPS
import app.karaoketv.search.groupSign

private const val KEYS_IN_ROW = 3
private val KEY_HEIGHT = 68.dp
private val KEY_WIDTH = (KEYBOARD_WIDTH - KEY_SPACING * (KEYS_IN_ROW - 1)) / KEYS_IN_ROW

/** [sign] добавляется в строку поиска по нажатию. */
private data class PhoneKey(val text: String, val sign: Char)

private enum class PhoneLayout(@StringRes val title: Int, val keys: List<PhoneKey>) {
    RUSSIAN(R.string.key_russian, RUSSIAN_GROUPS.map(::groupKey)),
    LATIN(R.string.key_latin, LATIN_GROUPS.map(::groupKey)),
    DIGITS(R.string.key_digits, "1234567890".map { PhoneKey(it.toString(), it) }),
}

private fun groupKey(group: String) = PhoneKey(group.uppercase().toList().joinToString(" "), groupSign(group))

@Composable
fun PhoneKeyboard(
    firstKeyFocus: FocusRequester,
    onLetter: (Char) -> Unit,
    onErase: () -> Unit,
    onClear: () -> Unit,
) {
    var layout by remember { mutableStateOf(PhoneLayout.RUSSIAN) }
    var isLayoutChanged by remember { mutableStateOf(false) }

    LaunchedEffect(layout) {
        if (isLayoutChanged) firstKeyFocus.requestFocus()
    }

    Column(verticalArrangement = Arrangement.spacedBy(KEY_SPACING)) {
        layout.keys.chunked(KEYS_IN_ROW).forEach { rowKeys ->
            Row(horizontalArrangement = Arrangement.spacedBy(KEY_SPACING)) {
                rowKeys.forEach { key ->
                    KeyboardKey(
                        text = key.text,
                        width = KEY_WIDTH,
                        height = KEY_HEIGHT,
                        modifier = if (key == layout.keys.first()) Modifier.focusRequester(firstKeyFocus) else Modifier,
                        onClick = { onLetter(key.sign) },
                    )
                }
                if (layout.keys.last() in rowKeys) {
                    KeyboardKey(
                        text = stringResource(R.string.key_erase),
                        width = KEY_WIDTH,
                        height = KEY_HEIGHT,
                        containerColor = LocalKaraokeColors.current.haze,
                        onLongClick = onClear,
                        onClick = onErase,
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(KEY_SPACING)) {
            KeyboardKey(
                text = stringResource(R.string.key_space),
                width = KEY_WIDTH,
                containerColor = LocalKaraokeColors.current.haze,
                onClick = { onLetter(' ') },
            )
            PhoneLayout.entries.filter { it != layout }.forEach { otherLayout ->
                KeyboardKey(
                    text = stringResource(otherLayout.title),
                    width = KEY_WIDTH,
                    containerColor = LocalKaraokeColors.current.haze,
                    onClick = {
                        isLayoutChanged = true
                        layout = otherLayout
                    },
                )
            }
        }
    }
}
