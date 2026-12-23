/** Пределы тональности и скорости, перевод полутонов в коэффициент высоты звука. */
package app.karaoketv.player

import kotlin.math.pow

private const val SEMITONES_IN_OCTAVE = 12f

val PITCH_RANGE = -6..6

const val ORIGINAL_SPEED_PERCENT = 100
const val SPEED_STEP_PERCENT = 5
val SPEED_PERCENT_RANGE = 50..150

fun pitchFactor(semitones: Int): Float = 2f.pow(semitones / SEMITONES_IN_OCTAVE)
