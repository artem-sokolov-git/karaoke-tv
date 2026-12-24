/** Видеоэффект «кассета VHS»: каждый кадр проходит через шейдер на видеочипе. */
package app.karaoketv.player

import android.content.Context
import android.opengl.GLES20
import androidx.annotation.OptIn
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import app.karaoketv.R

/** Кассете чёткость не нужна, а маленький кадр приставка обрабатывает быстрее. */
private const val MAX_HEIGHT = 720
private const val TIME_LOOP_MICROSECONDS = 100_000_000L
private const val MICROSECONDS_IN_SECOND = 1_000_000f
private const val CORNER_COUNT = 4

@OptIn(UnstableApi::class)
class VhsEffect : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean) = VhsShaderProgram(context, useHdr)
}

@OptIn(UnstableApi::class)
class VhsShaderProgram(context: Context, useHdr: Boolean) : BaseGlShaderProgram(useHdr, 1) {
    private val program = GlProgram(context, R.raw.vhs_vertex, R.raw.vhs_fragment).apply {
        setBufferAttribute(
            "aFramePosition",
            GlUtil.getNormalizedCoordinateBounds(),
            GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE,
        )
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size =
        if (inputHeight <= MAX_HEIGHT) {
            Size(inputWidth, inputHeight)
        } else {
            Size(inputWidth * MAX_HEIGHT / inputHeight, MAX_HEIGHT)
        }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            program.use()
            program.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            program.setFloatUniform("uTime", presentationTimeUs % TIME_LOOP_MICROSECONDS / MICROSECONDS_IN_SECOND)
            program.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, CORNER_COUNT)
            GlUtil.checkGlError()
        } catch (error: GlUtil.GlException) {
            throw VideoFrameProcessingException(error, presentationTimeUs)
        }
    }

    override fun release() {
        super.release()
        program.delete()
    }
}
