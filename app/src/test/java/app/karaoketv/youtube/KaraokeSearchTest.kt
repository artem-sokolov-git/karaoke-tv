/** Проверка подсказок и отбора песен, найденных на YouTube. */
package app.karaoketv.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KaraokeSearchTest {
    @Test
    fun removesKaraokeWordFromSuggestions() {
        assertEquals(
            listOf("цой звезда", "let it go", "casino"),
            songSuggestions(listOf("караоке цой звезда", "цой звезда караоке", "karaoke let it go", "casino Karaoke", "караоке")),
        )
    }

    @Test
    fun keepsOnlyKaraokeVideos() {
        assertEquals("Виктор Цой - Звезда", foundSongName("Виктор Цой - Звезда (Караоке)"))
        assertEquals("Караоке. Кино - Звезда", foundSongName("Караоке. Кино - Звезда"))
        assertNull(foundSongName("КИНО - Звезда по имени Солнце"))
    }
}
