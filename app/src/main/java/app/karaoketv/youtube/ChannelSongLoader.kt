/** Загрузка песен канала, от новых к старым. */
package app.karaoketv.youtube

import app.karaoketv.storage.Song
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.channel.ChannelInfo
import org.schabi.newpipe.extractor.channel.tabs.ChannelTabInfo
import org.schabi.newpipe.extractor.channel.tabs.ChannelTabs

/** Каждая страница [songPages] запрашивается из сети, только когда до неё дошла очередь. */
class ChannelContent(val avatarUrl: String?, val songPages: Sequence<List<Song>>)

class ChannelSongLoader {
    fun load(channelUrl: String): ChannelContent {
        val info = ChannelInfo.getInfo(youTubeService, channelUrl)
        return ChannelContent(avatarUrl(info.avatars), songPages(info, channelUrl))
    }

    private fun songPages(info: ChannelInfo, channelUrl: String): Sequence<List<Song>> = sequence {
        val videosTab = info.tabs
            .firstOrNull { ChannelTabs.VIDEOS in it.contentFilters }
            ?: return@sequence
        val firstPage = ChannelTabInfo.getInfo(youTubeService, videosTab)
        yield(toSongs(firstPage.relatedItems, channelUrl))
        var nextPage = firstPage.nextPage
        while (nextPage != null) {
            val page = ChannelTabInfo.getMoreItems(youTubeService, videosTab, nextPage)
            yield(toSongs(page.items, channelUrl))
            nextPage = page.nextPage
        }
    }

    private fun toSongs(videos: List<InfoItem>, channelUrl: String): List<Song> = videos.mapNotNull { video ->
        songName(video.name)?.let { name ->
            Song(
                videoId = youTubeService.streamLHFactory.getId(video.url),
                name = name,
                channelUrl = channelUrl,
            )
        }
    }
}
