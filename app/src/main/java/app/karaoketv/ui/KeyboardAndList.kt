/** Общая раскладка экранов поиска: красная полоса, клавиатура, список справа. */
package app.karaoketv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text

private val SCREEN_PADDING = 48.dp
private val LIST_TOP = 27.dp
private val LANDSCAPE_LIST_TOP = 76.dp
private val TITLE_SHADOW_OFFSET = 3.dp
private val PANEL_SPACING = 32.dp

/**
 * [caption] — японская подпись на красной полосе.
 * [onQueryEdit] получает правку, а не готовый текст: так быстрые нажатия не теряются до перерисовки экрана.
 * [isOnLandscape] — главный экран: пейзаж на весь фон, а список начинается вровень с клавиатурой.
 */
@Composable
fun KeyboardAndList(
    query: String,
    hint: String,
    caption: String,
    firstKeyFocus: FocusRequester,
    onQueryEdit: (edit: (String) -> String) -> Unit,
    modifier: Modifier = Modifier,
    isForChannel: Boolean = false,
    isOnLandscape: Boolean = false,
    listState: LazyListState = rememberLazyListState(),
    belowKeyboard: @Composable () -> Unit = {},
    listContent: LazyListScope.() -> Unit,
) {
    val colors = LocalKaraokeColors.current
    val background = if (isOnLandscape) {
        Modifier.landscapeBackground(colors)
    } else {
        Modifier.poolBackground(colors, width = COVER_STRIP_WIDTH + PANEL_SPACING + KEYBOARD_WIDTH + PANEL_SPACING / 2)
    }
    Row(
        modifier = modifier
            .fillMaxSize()
            .then(background)
            .padding(end = SCREEN_PADDING),
        horizontalArrangement = Arrangement.spacedBy(PANEL_SPACING),
    ) {
        CoverStrip(caption)
        Column(
            modifier = Modifier.padding(top = LIST_TOP).width(KEYBOARD_WIDTH),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = query.ifEmpty { hint },
                style = MaterialTheme.typography.headlineSmall.copy(shadow = titleShadow(colors.ink)),
                maxLines = 1,
                overflow = TextOverflow.StartEllipsis,
            )
            val onLetter = { letter: Char -> onQueryEdit { (it + letter).trimStart() } }
            val onErase = { onQueryEdit { it.dropLast(1) } }
            val onClear = { onQueryEdit { "" } }
            if (isForChannel) {
                ChannelKeyboard(firstKeyFocus, onLetter, onErase, onClear)
            } else {
                PhoneKeyboard(firstKeyFocus, onLetter, onErase, onClear)
            }
            belowKeyboard()
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                // С последней строки «вниз» не должно уводить на клавиатуру.
                .focusProperties {
                    onExit = { if (requestedFocusDirection == FocusDirection.Down) cancelFocusChange() }
                }
                .focusGroup(),
            contentPadding = PaddingValues(top = if (isOnLandscape) LANDSCAPE_LIST_TOP else LIST_TOP, bottom = LIST_TOP),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = listContent,
        )
    }
}

@Composable
private fun titleShadow(color: Color): Shadow {
    val offset = with(LocalDensity.current) { TITLE_SHADOW_OFFSET.toPx() }
    return Shadow(color, Offset(offset, offset))
}

@Composable
fun ListTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

/** Пояснение на главном экране, где под текстом пейзаж. */
@Composable
fun Notice(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier
            .background(LocalKaraokeColors.current.depth, RoundedCornerShape(CORNER_RADIUS))
            .padding(16.dp),
    )
}

@Composable
fun TwoLineRow(
    title: String,
    details: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    mark: (@Composable () -> Unit)? = null,
) {
    val colors = LocalKaraokeColors.current
    ListItem(
        selected = false,
        onClick = onClick,
        onLongClick = onLongClick,
        headlineContent = { Text(title, style = MaterialTheme.typography.titleMedium) },
        leadingContent = icon?.let { { it() } },
        trailingContent = mark?.let { { it() } },
        supportingContent = details?.let { { Text(it, style = MaterialTheme.typography.bodyMedium) } },
        shape = ListItemDefaults.shape(RoundedCornerShape(CORNER_RADIUS)),
        scale = ListItemDefaults.scale(focusedScale = 1f),
        colors = ListItemDefaults.colors(
            containerColor = colors.depth,
            contentColor = Color.White,
            focusedContainerColor = colors.selected,
            focusedContentColor = colors.ink,
            pressedContainerColor = colors.selected,
            pressedContentColor = colors.ink,
        ),
        modifier = modifier.liftedWhenSelected(),
    )
}
