/** Проверка отбора каналов по названию. */
package app.karaoketv.search

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelNamesTest {
    @Test
    fun findsPartOfNameInAnyAlphabet() {
        assertTrue(isChannelNameMatching("Ромашка Live", "ROMASHKA"))
        assertTrue(isChannelNameMatching("Ромашка Live", "romashkal"))
        assertTrue(isChannelNameMatching("Romashka Karaoke", "ромашка"))
    }

    @Test
    fun ignoresPositionOfKaraokeWord() {
        assertTrue(isChannelNameMatching("Ромашка Караоке", "karaokeromashka"))
        assertTrue(isChannelNameMatching("Karaoke 7X", "караоке 7x"))
    }

    @Test
    fun rejectsOtherNames() {
        assertFalse(isChannelNameMatching("Песни Хором", "romashka"))
        assertFalse(isChannelNameMatching("VELAS", "karaoke7x"))
    }
}
