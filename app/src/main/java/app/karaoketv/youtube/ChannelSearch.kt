/** Поиск каналов YouTube по идентификатору и по части названия. */
package app.karaoketv.youtube

import app.karaoketv.search.isChannelNameMatching
import app.karaoketv.search.mentionsKaraoke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.schabi.newpipe.extractor.Image
import org.schabi.newpipe.extractor.channel.ChannelInfo
import org.schabi.newpipe.extractor.channel.ChannelInfoItem
import org.schabi.newpipe.extractor.exceptions.ContentNotAvailableException
import org.schabi.newpipe.extractor.search.SearchInfo
import org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory

/** [subscriberCount] равен null, если канал скрывает число подписчиков. */
data class FoundChannel(
    val url: String,
    val name: String,
    val subscriberCount: Long?,
    val avatarUrl: String?,
)

/** Первым идёт канал с точным идентификатором, за ним каналы, в названии которых есть [query], от крупных к мелким. */
suspend fun findChannels(query: String): List<FoundChannel> = coroutineScope {
    val exactChannel = async(Dispatchers.IO) { findByHandle(query) }
    val similarChannels = async(Dispatchers.IO) { findByName(query) }
    (listOfNotNull(exactChannel.await()) + similarChannels.await()).distinctBy(FoundChannel::url)
}

private fun findByHandle(query: String): FoundChannel? {
    val handle = query.trim().lowercase()
    if (' ' in handle) return null
    val channel = try {
        ChannelInfo.getInfo(youTubeService, "https://www.youtube.com/@$handle")
    } catch (_: ContentNotAvailableException) {
        return null
    }
    return foundChannel(channel.url, channel.name, channel.subscriberCount, channel.avatars)
}

/** Слово «караоке» в запросе поднимает нужные каналы над однофамильцами. */
private fun findByName(query: String): List<FoundChannel> {
    val text = query.trim().lowercase()
    val searchQuery = youTubeService.searchQHFactory.fromQuery(
        if (mentionsKaraoke(text)) text else "$text караоке",
        listOf(YoutubeSearchQueryHandlerFactory.CHANNELS),
        "",
    )
    return SearchInfo.getInfo(youTubeService, searchQuery).relatedItems
        .filterIsInstance<ChannelInfoItem>()
        .filter { isChannelNameMatching(it.name, text) }
        .map { foundChannel(it.url, it.name, it.subscriberCount, it.thumbnails) }
        .sortedByDescending { it.subscriberCount ?: 0 }
}

private fun foundChannel(url: String, name: String, subscriberCount: Long, avatars: List<Image>) =
    FoundChannel(url, name, subscriberCount.takeIf { it >= 0 }, avatarUrl(avatars))
