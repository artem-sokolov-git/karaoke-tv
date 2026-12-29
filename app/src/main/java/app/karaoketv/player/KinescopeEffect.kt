/** Эффект «Кинескоп»: шейдер на видеочипе рисует кадр как на старом телевизоре и ищет в видео чёрные поля. */
package app.karaoketv.player

import android.content.Context
import android.opengl.GLES20
import androidx.annotation.OptIn
import androidx.annotation.RawRes
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import app.karaoketv.R
import java.nio.ByteBuffer
import kotlin.math.abs

/** Одна высота для любого видео: приставке легче, а строки всегда одной толщины. */
private const val FRAME_HEIGHT = 720
private const val CORNER_COUNT = 4
private const val SAMPLE_WIDTH = 320
private const val SAMPLE_HEIGHT = 45
private const val BYTES_IN_PIXEL = 4
private const val SAMPLE_INTERVAL_MICROSECONDS = 500_000L

@OptIn(UnstableApi::class)
class KinescopeEffect(private val onBlackBarsChange: (Boolean) -> Unit) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean) = KinescopeProgram(context, useHdr, onBlackBarsChange)
}

@OptIn(UnstableApi::class)
class KinescopeProgram(
    context: Context,
    useHdr: Boolean,
    private val onBlackBarsChange: (Boolean) -> Unit,
) : BaseGlShaderProgram(useHdr, 1) {
    private val kinescope = createProgram(context, R.raw.kinescope)
    private val brightness = createProgram(context, R.raw.brightness)
    private val pixels = ByteBuffer.allocateDirect(SAMPLE_WIDTH * SAMPLE_HEIGHT * BYTES_IN_PIXEL)
    private val bars = BlackBars()
    private var frameSize = Size.UNKNOWN
    private var sampledAt: Long? = null

    override fun configure(inputWidth: Int, inputHeight: Int): Size =
        Size(inputWidth * FRAME_HEIGHT / inputHeight, FRAME_HEIGHT).also { frameSize = it }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            val previous = sampledAt
            if (previous == null || abs(presentationTimeUs - previous) >= SAMPLE_INTERVAL_MICROSECONDS) {
                sampledAt = presentationTimeUs
                findBlackBars(measureBrightness(inputTexId))
            }
            kinescope.draw(inputTexId)
        } catch (error: GlUtil.GlException) {
            throw VideoFrameProcessingException(error, presentationTimeUs)
        }
    }

    private fun findBlackBars(brightness: ByteArray) {
        val sample = barWidth(brightness, SAMPLE_WIDTH, SAMPLE_HEIGHT) ?: return
        val wereFound = bars.areFound
        bars.add(sample)
        if (bars.areFound != wereFound) onBlackBarsChange(bars.areFound)
    }

    /** Мелкая копия кадра рисуется в углу того же буфера: готовый кадр потом ляжет поверх неё. */
    private fun measureBrightness(inputTexId: Int): ByteArray {
        GLES20.glViewport(0, 0, SAMPLE_WIDTH, SAMPLE_HEIGHT)
        brightness.draw(inputTexId)
        pixels.rewind()
        GLES20.glReadPixels(0, 0, SAMPLE_WIDTH, SAMPLE_HEIGHT, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pixels)
        GLES20.glViewport(0, 0, frameSize.width, frameSize.height)
        return ByteArray(SAMPLE_WIDTH * SAMPLE_HEIGHT) { pixels.get(it * BYTES_IN_PIXEL) }
    }

    override fun release() {
        super.release()
        kinescope.delete()
        brightness.delete()
    }
}

@OptIn(UnstableApi::class)
private fun createProgram(context: Context, @RawRes shader: Int) =
    GlProgram(context, R.raw.video_vertex, shader).apply {
        setBufferAttribute(
            "aFramePosition",
            GlUtil.getNormalizedCoordinateBounds(),
            GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE,
        )
    }

@OptIn(UnstableApi::class)
private fun GlProgram.draw(inputTexId: Int) {
    use()
    setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
    bindAttributesAndUniforms()
    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, CORNER_COUNT)
    GlUtil.checkGlError()
}
