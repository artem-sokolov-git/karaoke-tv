/** Чёрные поля по бокам старого клипа, который вложили в широкое видео вместе с полями. */
package app.karaoketv.player

import kotlin.math.abs

/** Слова песни часто заходят на поля, поэтому чёрным может быть не весь столбец. */
private const val BLACK_SHARE = 0.7f
private const val BLACK_LEVEL = 14
private const val MAX_ASYMMETRY = 0.02f
private const val WIDE_RATIO = 16f / 9
private const val SAMPLES_TO_TRUST = 6
private val PICTURE_RATIOS = 0.9f..1.5f

/** Ширина одного поля в долях кадра. Ноль — полей нет, null — кадр почти чёрный, и судить рано. */
fun barWidth(brightness: ByteArray, width: Int, height: Int): Float? {
    fun isBlack(column: Int): Boolean {
        val blackRows = (0 until height).count { (brightness[it * width + column].toInt() and 0xFF) < BLACK_LEVEL }
        return blackRows >= height * BLACK_SHARE
    }

    val left = (0 until width).firstOrNull { !isBlack(it) } ?: return null
    val right = (0 until width).first { !isBlack(width - 1 - it) }
    val isSymmetric = abs(left - right) <= width * MAX_ASYMMETRY
    return if (isSymmetric) minOf(left, right).toFloat() / width else 0f
}

/** Верит полям, только если они держатся несколько кадров подряд: тёмная сцена не должна сойти за поля. */
class BlackBars {
    private val samples = ArrayDeque<Float>()

    var width = 0f
        private set

    fun add(sample: Float) {
        samples.addLast(sample)
        if (samples.size > SAMPLES_TO_TRUST) samples.removeFirst()
        val narrowest = samples.min()
        val isPictureOld = (1 - 2 * narrowest) * WIDE_RATIO in PICTURE_RATIOS
        width = when {
            !isPictureOld -> 0f
            samples.size < SAMPLES_TO_TRUST -> width
            width == 0f -> narrowest
            else -> minOf(width, narrowest)
        }
    }
}
