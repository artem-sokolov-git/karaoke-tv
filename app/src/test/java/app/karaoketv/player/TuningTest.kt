/** Проверка перевода полутонов в коэффициент высоты. */
package app.karaoketv.player

import org.junit.Assert.assertEquals
import org.junit.Test

class TuningTest {
    @Test
    fun zeroSemitonesKeepsOriginalPitch() = assertEquals(1f, pitchFactor(0), 0f)

    @Test
    fun octaveDoublesPitch() = assertEquals(2f, pitchFactor(12), 0.0001f)

    @Test
    fun oppositeShiftsCancelOut() = assertEquals(1f, pitchFactor(3) * pitchFactor(-3), 0.0001f)
}
