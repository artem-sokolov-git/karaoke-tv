/** Эффекты видео: каждый кадр проходит через шейдер на видеочипе. */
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
import app.karaoketv.storage.VideoEffect

/** Одна высота для любого видео: приставке легче, а строки кинескопа всегда одной толщины. */
const val FRAME_HEIGHT = 720
private const val CORNER_COUNT = 4

@OptIn(UnstableApi::class)
fun VideoEffect.toShaderEffect(): ShaderEffect? = when (this) {
    VideoEffect.NONE -> null
    VideoEffect.KINESCOPE -> ShaderEffect(::KinescopeProgram)
    VideoEffect.NEON -> ShaderEffect { context, useHdr -> ShaderEffectProgram(context, R.raw.neon, useHdr) }
}

@OptIn(UnstableApi::class)
class ShaderEffect(private val createProgram: (Context, useHdr: Boolean) -> ShaderEffectProgram) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean) = createProgram(context, useHdr)
}

@OptIn(UnstableApi::class)
open class ShaderEffectProgram(context: Context, @RawRes shader: Int, useHdr: Boolean) : BaseGlShaderProgram(useHdr, 1) {
    protected val program = createProgram(context, shader)

    override fun configure(inputWidth: Int, inputHeight: Int) =
        Size(inputWidth * FRAME_HEIGHT / inputHeight, FRAME_HEIGHT)

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            prepareFrame(inputTexId, presentationTimeUs)
            program.draw(inputTexId)
        } catch (error: GlUtil.GlException) {
            throw VideoFrameProcessingException(error, presentationTimeUs)
        }
    }

    /** Вызывается перед рисованием кадра: здесь можно измерить кадр и настроить шейдер. */
    protected open fun prepareFrame(inputTexId: Int, presentationTimeUs: Long) = Unit

    protected fun createProgram(context: Context, @RawRes shader: Int) =
        GlProgram(context, R.raw.video_vertex, shader).apply {
            setBufferAttribute(
                "aFramePosition",
                GlUtil.getNormalizedCoordinateBounds(),
                GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE,
            )
        }

    protected fun GlProgram.draw(inputTexId: Int) {
        use()
        setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
        bindAttributesAndUniforms()
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, CORNER_COUNT)
        GlUtil.checkGlError()
    }

    override fun release() {
        super.release()
        program.delete()
    }
}
