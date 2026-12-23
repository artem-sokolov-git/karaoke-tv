/** Проверка отбора караоке и очистки названий. */
package app.karaoketv.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SongTitleTest {
    @Test
    fun removesKaraokeLabels() {
        assertEquals("Zivert - Рокки", songName("Zivert - Рокки [ ПОЙ ПОД БИТ ] КАРАОКЕ | КАВЕР МИНУС"))
        assertEquals("MACAN - Stories", songName("MACAN - Stories (Караоке) ПОЙ ПОД БИТ ] КАВЕР МИНУС | ТЕКСТ ПЕСНИ"))
        assertEquals("Баста - Сансара", songName("Баста - Сансара (Караоке)"))
        assertEquals("Eagles - Desperado", songName("Eagles - Desperado (Karaoke Version)"))
        assertEquals("Bush • Glycerine", songName("Bush • Glycerine (CC Karaoke / Instrumental) [UVR]"))
        assertEquals("Тателер Ghetto Dogs", songName("Тателер [Караоке, Минус, Сөзі] Ghetto Dogs"))
    }

    @Test
    fun removesKaraokeWordWithoutBrackets() {
        assertEquals("Adele - Hello", songName("Adele - Hello | Karaoke"))
        assertEquals("кучер & janaga - по щекам слёзы", songName("кучер & janaga - по щекам слёзы караоке + минус (Премьера 2020)"))
    }

    @Test
    fun understandsMarksSeparatedByBars() {
        assertEquals("Sevak | Беги", songName("КАРАОКЕ | Sevak | Беги (Кавер минус от Studio-Man)"))
        assertEquals("Emin | Отпусти и лети", songName("КАРАОКЕ | Emin | Отпусти и лети | (Кавер минус от Studio-Man)"))
        assertEquals("Птичка | Hammali & Navai", songName("Птичка | Hammali & Navai | Караоке (Кавер минус от Studio-Man)"))
        assertEquals("ALEKSEEV | Как ты там", songName("ALEKSEEV | Как ты там | Караоке (КаверМинус от  Studio-Man)"))
        assertEquals("Соло | Мот", songName("Соло | Мот | Кавер минус"))
        assertEquals("Вечера | Rauf & Faik", songName("Вечера | Rauf & Faik |Кавер минус"))
        assertEquals("Ты уйдешь | Комиссар", songName("Ты уйдешь | Комиссар | ЗОЛОТОЙ ХИТ КАРАОКЕ"))
        assertEquals("LOBODA |Твои глаза", songName("LOBODA |Твои глаза | Караоке Ремикс (Кавер минус)"))
    }

    @Test
    fun keepsLabelOfVersionWithVoice() {
        assertEquals("Бонд с кнопкой - Кухни", songName("Бонд с кнопкой - Кухни (КАРАОКЕ МИНУС)"))
        assertEquals("Бонд с кнопкой - Кухни (КАРАОКЕ+)", songName("Бонд с кнопкой - Кухни (КАРАОКЕ+)"))
    }

    @Test
    fun skipsVideosThatAreNotKaraoke() {
        assertNull(songName("Ромашка Караоке - Важные новости"))
        assertNull(songName("Ромашка Караоке - Что будет дальше? #ромашкакараоке #ромашка #караоке"))
        assertNull(songName("ЛУЧШИЕ МОМЕНТЫ СТРИМА #3 🎧🎤 МУЗЫКАЛЬНЫЙ СТРИМ / КАРАОКЕ СТРИМ / РОМАШКА ЛАЙВ"))
        assertNull(songName("В ЛЕСУ РОДИЛАСЬ ЁЛОЧКА - РОМАШКА ЛАЙВ КАВЕР / НОВЫЙ ГОД 2022 / РОМАШКА КАРАОКЕ"))
        assertNull(songName("ОДИНОЧКА - Александра Макарова (Максим cover) / РОМАШКА ЛАЙВ"))
        assertNull(songName("Eagles - Desperado (Instrumental Visualizer)"))
    }
}
