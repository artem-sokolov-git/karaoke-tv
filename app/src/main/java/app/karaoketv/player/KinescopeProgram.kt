/** Кинескоп: дважды в секунду ищет чёрные поля внутри видео и рисует на них корпус телевизора. */
package app.karaoketv.player

import android.content.Context
import android.opengl.GLES20
import androidx.annotation.OptIn
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import app.karaoketv.R
import java.nio.ByteBuffer
import kotlin.math.abs

private const val SAMPLE_WIDTH = 320
private const val SAMPLE_HEIGHT = 45
private const val BYTES_IN_PIXEL = 4
private const val SAMPLE_INTERVAL_MICROSECONDS = 500_000L

@OptIn(UnstableApi::class)
class KinescopeProgram(context: Context, useHdr: Boolean) : ShaderEffectProgram(context, R.raw.kinescope, useHdr) {
    private val brightnessProgram = createProgram(context, R.raw.brightness)
    private val pixels = ByteBuffer.allocateDirect(SAMPLE_WIDTH * SAMPLE_HEIGHT * BYTES_IN_PIXEL)
    private val bars = BlackBars()
    private var frameSize = Size.UNKNOWN
    private var sampledAt: Long? = null

    override fun configure(inputWidth: Int, inputHeight: Int): Size =
        super.configure(inputWidth, inputHeight).also { frameSize = it }

    override fun prepareFrame(inputTexId: Int, presentationTimeUs: Long) {
        val previous = sampledAt
        if (previous == null || abs(presentationTimeUs - previous) >= SAMPLE_INTERVAL_MICROSECONDS) {
            sampledAt = presentationTimeUs
            barWidth(measureBrightness(inputTexId), SAMPLE_WIDTH, SAMPLE_HEIGHT)?.let(bars::add)
        }
        program.setFloatUniform("uBarWidth", bars.width)
    }

    /** Мелкая копия кадра рисуется в углу того же буфера: готовый кадр потом ляжет поверх неё. */
    private fun measureBrightness(inputTexId: Int): ByteArray {
        GLES20.glViewport(0, 0, SAMPLE_WIDTH, SAMPLE_HEIGHT)
        brightnessProgram.draw(inputTexId)
        pixels.rewind()
        GLES20.glReadPixels(0, 0, SAMPLE_WIDTH, SAMPLE_HEIGHT, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pixels)
        GLES20.glViewport(0, 0, frameSize.width, frameSize.height)
        return ByteArray(SAMPLE_WIDTH * SAMPLE_HEIGHT) { pixels.get(it * BYTES_IN_PIXEL) }
    }

    override fun release() {
        super.release()
        brightnessProgram.delete()
    }
}
