/** Поиск караоке по всему YouTube и подсказки к набранному тексту. */
package app.karaoketv.youtube

import app.karaoketv.search.mentionsKaraoke
import app.karaoketv.storage.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.search.SearchInfo
import org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.stream.StreamType

private val KARAOKE_WORD = Regex("""(?<!\p{L})(?:караоке|karaoke)(?!\p{L})""", RegexOption.IGNORE_CASE)
private val SPACES = Regex("""\s+""")

data class FoundSong(
    val song: Song,
    val channelName: String,
    val channelAvatarUrl: String?,
    val durationSeconds: Long,
)

/** Слово «караоке» впереди направляет подсказки YouTube к песням, в самих подсказках оно не нужно. */
suspend fun suggestSongs(text: String): List<String> = withContext(Dispatchers.IO) {
    songSuggestions(youTubeService.suggestionExtractor.suggestionList("караоке ${text.trim().lowercase()}"))
}

fun songSuggestions(suggestions: List<String>): List<String> = suggestions
    .map { it.replace(KARAOKE_WORD, " ").replace(SPACES, " ").trim() }
    .filter(String::isNotEmpty)
    .distinct()

suspend fun findSongs(text: String): List<FoundSong> = withContext(Dispatchers.IO) {
    val query = text.trim().lowercase()
    val searchQuery = youTubeService.searchQHFactory.fromQuery(
        if (mentionsKaraoke(query)) query else "$query караоке",
        listOf(YoutubeSearchQueryHandlerFactory.VIDEOS),
        "",
    )
    SearchInfo.getInfo(youTubeService, searchQuery).relatedItems
        .filterIsInstance<StreamInfoItem>()
        .filter { it.streamType == StreamType.VIDEO_STREAM }
        .mapNotNull(::foundSong)
        .distinctBy { it.song.videoId }
}

/** Выбирает человек, поэтому отбор мягче, чем в каналах: достаточно слова «караоке» в названии. */
fun foundSongName(videoTitle: String): String? =
    songName(videoTitle) ?: videoTitle.trim().takeIf(KARAOKE_WORD::containsMatchIn)

private fun foundSong(video: StreamInfoItem): FoundSong? {
    val name = foundSongName(video.name) ?: return null
    return FoundSong(
        song = Song(
            videoId = youTubeService.streamLHFactory.getId(video.url),
            name = name,
            channelUrl = video.uploaderUrl.orEmpty(),
        ),
        channelName = video.uploaderName.orEmpty(),
        channelAvatarUrl = avatarUrl(video.uploaderAvatars),
        durationSeconds = video.duration,
    )
}
