/** Проверяет поиск чёрных полей внутри широкого видео. */
package app.karaoketv.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val WIDTH = 100
private const val HEIGHT = 20

class BlackBarsTest {
    private fun frame(brightness: (column: Int, row: Int) -> Int) =
        ByteArray(WIDTH * HEIGHT) { brightness(it % WIDTH, it / WIDTH).toByte() }

    private fun barWidthOf(brightness: (column: Int, row: Int) -> Int) = barWidth(frame(brightness), WIDTH, HEIGHT)

    @Test
    fun `finds bars even with words over them`() {
        assertEquals(0.2f, barWidthOf { column, row -> if (column in 20..79 || row in 14..17) 200 else 5 })
    }

    @Test
    fun `sees no bars in wide video`() {
        assertEquals(0f, barWidthOf { _, _ -> 200 })
    }

    @Test
    fun `ignores darkness on one side`() {
        assertEquals(0f, barWidthOf { column, _ -> if (column < 30) 5 else 200 })
    }

    @Test
    fun `does not judge black frame`() {
        assertNull(barWidthOf { _, _ -> 0 })
    }

    @Test
    fun `trusts bars only after several frames`() {
        val bars = BlackBars()
        repeat(5) { bars.add(0.125f) }
        assertFalse(bars.areFound)
        bars.add(0.125f)
        assertTrue(bars.areFound)
    }

    @Test
    fun `dark scene keeps bars and wide scene removes them`() {
        val bars = BlackBars()
        repeat(6) { bars.add(0.125f) }
        repeat(3) { bars.add(0.2f) }
        assertTrue(bars.areFound)
        bars.add(0f)
        assertFalse(bars.areFound)
    }
}
