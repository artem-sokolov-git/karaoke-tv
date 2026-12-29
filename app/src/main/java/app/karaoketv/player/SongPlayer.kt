/** Плеер песни: видео и звук отдельными потоками, тональность, скорость, перемотка. */
package app.karaoketv.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.util.EventLogger
import app.karaoketv.youtube.SongStreams
import app.karaoketv.youtube.youTubeClient

private const val SEEK_STEP_MILLISECONDS = 10_000L

@OptIn(UnstableApi::class)
class SongPlayer(context: Context, private val isKinescopeOn: Boolean, onBlackBarsChange: (Boolean) -> Unit) {
    private val exoPlayer = ExoPlayer.Builder(context)
        .setSeekBackIncrementMs(SEEK_STEP_MILLISECONDS)
        .setSeekForwardIncrementMs(SEEK_STEP_MILLISECONDS)
        .build()
        .apply {
            addAnalyticsListener(EventLogger())
            playWhenReady = true
            if (isKinescopeOn) setVideoEffects(listOf(KinescopeEffect(onBlackBarsChange)))
        }

    val player: Player get() = exoPlayer

    fun play(streams: SongStreams, startPosition: Long) {
        val httpSources = OkHttpDataSource.Factory(youTubeClient)
        val sources = ProgressiveMediaSource.Factory { ChunkedDataSource(httpSources.createDataSource()) }
            .setLoadErrorHandlingPolicy(ExpiredLinkPolicy())
        exoPlayer.setMediaSource(
            MergingMediaSource(
                sources.createMediaSource(MediaItem.fromUri(streams.videoUrl)),
                sources.createMediaSource(MediaItem.fromUri(streams.audioUrl)),
            ),
            startPosition,
        )
        exoPlayer.prepare()
    }

    fun tune(semitones: Int, speedPercent: Int) {
        exoPlayer.playbackParameters = PlaybackParameters(speedPercent / 100f, pitchFactor(semitones))
    }

    fun togglePause() {
        exoPlayer.playWhenReady = !exoPlayer.playWhenReady
    }

    fun seekBack() = exoPlayer.seekBack()

    fun seekForward() = exoPlayer.seekForward()

    /** Успевало ли устройство показывать видео; null, если до видео не дошло. */
    fun frameReport(): String? {
        val counters = exoPlayer.videoDecoderCounters ?: return null
        counters.ensureUpdated()
        return "видео ${exoPlayer.videoFormat?.height}p, кинескоп ${if (isKinescopeOn) "включён" else "выключен"}, кадров показано ${counters.renderedOutputBufferCount}, " +
            "пропущено ${counters.droppedBufferCount}"
    }

    fun release() = exoPlayer.release()
}
