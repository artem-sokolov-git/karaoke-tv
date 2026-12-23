/** Ссылки на видео и звук песни. */
package app.karaoketv.youtube

import org.schabi.newpipe.extractor.MediaFormat
import org.schabi.newpipe.extractor.stream.AudioTrackType
import org.schabi.newpipe.extractor.stream.DeliveryMethod
import org.schabi.newpipe.extractor.stream.StreamInfo

private const val MAX_VIDEO_HEIGHT = 1080

data class SongStreams(val title: String, val videoUrl: String, val audioUrl: String)

class SongStreamLoader {
    fun load(videoId: String): SongStreams {
        val info = StreamInfo.getInfo(youTubeService, "https://www.youtube.com/watch?v=$videoId")

        val video = info.videoOnlyStreams
            .filter { it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP && it.isUrl }
            .filter { it.codec.orEmpty().startsWith("avc1") && it.height <= MAX_VIDEO_HEIGHT }
            .maxByOrNull { it.height }
        val audio = info.audioStreams
            .filter { it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP && it.isUrl }
            .filter { it.format == MediaFormat.M4A }
            .filter { it.audioTrackType == null || it.audioTrackType == AudioTrackType.ORIGINAL }
            .maxByOrNull { it.averageBitrate }

        return SongStreams(
            title = info.name,
            videoUrl = checkNotNull(video) { "Нет подходящего видео" }.content,
            audioUrl = checkNotNull(audio) { "Нет подходящего звука" }.content,
        )
    }
}
