/** Экран каналов: поиск на YouTube, добавление и удаление. */
package app.karaoketv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import app.karaoketv.R
import app.karaoketv.diagnostics.Journal
import app.karaoketv.storage.Channel
import app.karaoketv.storage.ChannelStatus
import app.karaoketv.storage.ChannelWithSongCount
import app.karaoketv.youtube.FoundChannel
import app.karaoketv.youtube.findChannels
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private const val CHANNELS_CAPTION = "チャンネル"
private const val TYPING_PAUSE_MILLISECONDS = 700L
private val RUSSIAN_NUMBERS = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru"))

private sealed interface SearchState {
    data object Searching : SearchState
    data object Failed : SearchState
    data class Found(val channels: List<FoundChannel>) : SearchState
}

@Composable
fun ChannelsScreen(
    channels: List<ChannelWithSongCount>,
    statuses: Map<String, ChannelStatus>,
    onAdd: (Channel) -> Unit,
    onRemove: (url: String) -> Unit,
) {
    val firstKeyFocus = remember { FocusRequester() }
    var query by remember { mutableStateOf("") }
    var searchState by remember { mutableStateOf<SearchState>(SearchState.Searching) }

    BackHandler(enabled = query.isNotEmpty()) { query = "" }

    LaunchedEffect(Unit) { firstKeyFocus.requestFocus() }

    LaunchedEffect(query) {
        searchState = SearchState.Searching
        if (query.isBlank()) return@LaunchedEffect
        delay(TYPING_PAUSE_MILLISECONDS)
        searchState = try {
            SearchState.Found(findChannels(query))
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            Journal.problem("channels", "Не удалось найти каналы «$query»", error)
            SearchState.Failed
        }
    }

    KeyboardAndList(
        query = query,
        hint = stringResource(R.string.channel_search_hint),
        caption = CHANNELS_CAPTION,
        firstKeyFocus = firstKeyFocus,
        onQueryEdit = { edit -> query = edit(query) },
        isForChannel = true,
    ) {
        val state = searchState
        if (query.isBlank()) {
            item { ListTitle(stringResource(if (channels.isEmpty()) R.string.add_first_channel else R.string.my_channels)) }
            items(channels, key = { it.channel.url }) { item ->
                MyChannelRow(
                    item = item,
                    status = statuses[item.channel.url],
                    onRemove = {
                        firstKeyFocus.requestFocus()
                        onRemove(item.channel.url)
                    },
                )
            }
        } else if (state is SearchState.Found && state.channels.isNotEmpty()) {
            item { ListTitle(stringResource(R.string.choose_channel)) }
            items(state.channels, key = FoundChannel::url) { found ->
                val isAdded = channels.any { it.channel.url == found.url }
                TwoLineRow(
                    title = found.name,
                    details = foundChannelDetails(found, isAdded),
                    icon = { ChannelIcon(found.name, found.avatarUrl) },
                    onClick = {
                        if (!isAdded) {
                            firstKeyFocus.requestFocus()
                            onAdd(Channel(found.url, found.name, avatarUrl = found.avatarUrl))
                            query = ""
                        }
                    },
                )
            }
        } else {
            item {
                ListTitle(
                    stringResource(
                        when (state) {
                            SearchState.Searching -> R.string.searching_channels
                            SearchState.Failed -> R.string.channel_search_failed
                            is SearchState.Found -> R.string.channel_not_found
                        },
                    ),
                )
            }
        }
    }
}

/** Удаление подтверждается вторым нажатием OK. */
@Composable
private fun MyChannelRow(item: ChannelWithSongCount, status: ChannelStatus?, onRemove: () -> Unit) {
    var isRemovalAsked by remember { mutableStateOf(false) }
    TwoLineRow(
        title = item.channel.name,
        details = if (isRemovalAsked) stringResource(R.string.confirm_removal) else channelDetails(item, status),
        onClick = { if (isRemovalAsked) onRemove() else isRemovalAsked = true },
        modifier = Modifier.onFocusChanged { if (!it.isFocused) isRemovalAsked = false },
        icon = { ChannelIcon(item.channel.name, item.channel.avatarUrl) },
    )
}

@Composable
private fun channelDetails(item: ChannelWithSongCount, status: ChannelStatus?): String = when {
    status == ChannelStatus.LOADING && !item.channel.isFullyLoaded ->
        stringResource(R.string.channel_loading, item.songCount)
    status == ChannelStatus.FAILED -> stringResource(R.string.channel_failed, item.songCount)
    item.songCount == 0 -> stringResource(R.string.channel_without_karaoke)
    else -> stringResource(R.string.channel_songs, item.songCount)
}

@Composable
private fun foundChannelDetails(found: FoundChannel, isAdded: Boolean): String? = when {
    isAdded -> stringResource(R.string.channel_added)
    found.subscriberCount != null ->
        stringResource(R.string.subscribers, RUSSIAN_NUMBERS.format(found.subscriberCount))
    else -> null
}
