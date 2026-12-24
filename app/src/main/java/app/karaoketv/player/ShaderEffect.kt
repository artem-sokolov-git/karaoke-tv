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
private const val FRAME_HEIGHT = 720
private const val CORNER_COUNT = 4

@OptIn(UnstableApi::class)
fun VideoEffect.toShaderEffect(): ShaderEffect? = when (this) {
    VideoEffect.NONE -> null
    VideoEffect.KINESCOPE -> ShaderEffect(R.raw.kinescope)
    VideoEffect.NEON -> ShaderEffect(R.raw.neon)
}

@OptIn(UnstableApi::class)
class ShaderEffect(@param:RawRes private val shader: Int) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean) = ShaderEffectProgram(context, shader, useHdr)
}

@OptIn(UnstableApi::class)
class ShaderEffectProgram(context: Context, @RawRes shader: Int, useHdr: Boolean) : BaseGlShaderProgram(useHdr, 1) {
    private val program = GlProgram(context, R.raw.video_vertex, shader).apply {
        setBufferAttribute(
            "aFramePosition",
            GlUtil.getNormalizedCoordinateBounds(),
            GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE,
        )
    }

    override fun configure(inputWidth: Int, inputHeight: Int) =
        Size(inputWidth * FRAME_HEIGHT / inputHeight, FRAME_HEIGHT)

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            program.use()
            program.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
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
