/** Проверка поиска песен. */
package app.karaoketv.search

import app.karaoketv.storage.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class SongSearchTest {
    private val songs = listOf(
        "Баста - Сансара", "Анет Сай - Слёзы", "Zivert - Рокки", "MORGENSHTERN - ДУЛО",
        "JONY - Комета", "Jah Khalib - Лиловая", "Ramil’ - Сон", "Ramil' - Аромат",
    ).map { Song(videoId = it, name = it, channelUrl = "") }

    private fun assertFound(query: String, vararg names: String) =
        assertEquals(names.toList(), SongIndex(songs).search(query).songs.map(Song::name))

    /** Набирает слово так, как его набирают группами букв. */
    private fun groups(text: String): String = text.map { letter ->
        (RUSSIAN_GROUPS + LATIN_GROUPS).firstOrNull { letter in it }?.let(::groupSign) ?: letter
    }.joinToString("")

    @Test
    fun guessesUnknownWordByLettersOfKnownOnes() {
        val guesser = WordGuesser(listOf("прогноз", "гулять", "булка", "прости"))
        assertEquals(true, "прогул" in guesser.guesses(groups("прогул"), count = 12))
    }

    @Test
    fun readsTypedTextBySuggestion() {
        assertEquals("зем прог", typedReading("Земфира прогулка", groups("зем прог")))
        assertEquals(null, typedReading("Земфира прогулка", groups("зем небо")))
    }

    @Test
    fun findsByWordBeginnings() {
        assertFound("САНС", "Баста - Сансара")
        assertFound("бас сан", "Баста - Сансара")
        assertFound("анс")
    }

    @Test
    fun ignoresDifferenceBetweenRussianELetters() {
        assertFound("слез", "Анет Сай - Слёзы")
        assertFound("слёз", "Анет Сай - Слёзы")
    }

    @Test
    fun findsLatinNamesByRussianLetters() {
        assertFound("зив", "Zivert - Рокки")
        assertFound("моргенштерн", "MORGENSHTERN - ДУЛО")
        assertFound("джони", "JONY - Комета")
        assertFound("халиб", "Jah Khalib - Лиловая")
        assertFound("рамиль", "Ramil’ - Сон", "Ramil' - Аромат")
    }

    @Test
    fun findsLatinNamesByLatinLetters() {
        assertFound("k", "JONY - Комета", "Jah Khalib - Лиловая")
        assertFound("kha", "Jah Khalib - Лиловая")
        assertFound("jon", "JONY - Комета")
    }

    @Test
    fun prefersSpeechVariantWithSongs() {
        val index = SongIndex(songs)
        assertEquals("зиверт рокки", index.bestQuery(listOf("зеваете рокки", "зиверт рокки")))
        assertEquals("нет такой", index.bestQuery(listOf("нет такой", "и такой нет")))
    }

    @Test
    fun emptyQueryFindsNothing() = assertFound(" ")

    @Test
    fun showsDotsWhileSongsAreNotReady() {
        assertEquals("•• 99", unknownResult(groups("ко") + " 99").text)
        assertEquals("", unknownResult("").text)
    }

    @Test
    fun findsByLetterGroups() {
        assertFound(groups("санс"), "Баста - Сансара")
        assertFound(groups("бас сан"), "Баста - Сансара")
        assertFound(groups("слез"), "Анет Сай - Слёзы")
        assertFound(groups("щщщ"))
    }

    @Test
    fun findsLatinNamesByLetterGroups() {
        assertFound(groups("зив"), "Zivert - Рокки")
        assertFound(groups("моргенштерн"), "MORGENSHTERN - ДУЛО")
        assertFound(groups("джони"), "JONY - Комета")
        assertFound(groups("халиб"), "Jah Khalib - Лиловая")
        assertFound(groups("рамиль"), "Ramil’ - Сон", "Ramil' - Аромат")
    }

    @Test
    fun findsByLatinGroups() {
        assertFound(groups("zivert"), "Zivert - Рокки")
        assertFound(groups("khal"), "Jah Khalib - Лиловая")
        assertFound(groups("jony"), "JONY - Комета")
        assertFound(groups("sansara"), "Баста - Сансара")
        assertFound(groups("zzz"))
        assertEquals("ZIV", SongIndex(songs).search(groups("ziv")).text)
    }

    @Test
    fun combinesGroupsWithDigits() {
        val names = listOf("Король и 99 песен", "Король и 100 песен").map { Song(it, it, channelUrl = "") }
        val result = SongIndex(names).search(groups("кор") + " 99")
        assertEquals(listOf("Король и 99 песен"), result.songs.map(Song::name))
        assertEquals("КОР 99", result.text)
    }

    @Test
    fun showsLikelyWordInsteadOfGroups() {
        fun textFor(query: String) = SongIndex(songs).search(query).text
        assertEquals("САНС", textFor(groups("санс")))
        assertEquals("РАМИЛЬ ", textFor(groups("рамиль") + " "))
        assertEquals("•••", textFor(groups("щщщ")))
        assertEquals("СЛЁЗ", textFor("СЛЁЗ"))
    }

    @Test
    fun putsSongsWithTypedAlphabetFirst() {
        val names = listOf("Kalitka", "Kalitka Song", "Love Story", "Калина", "Ловец снов", "JONY - Калитка")
        val index = SongIndex(names.map { Song(it, it, channelUrl = "") })
        fun namesFor(query: String) = index.search(query).songs.map(Song::name)

        assertEquals(listOf("Калина", "JONY - Калитка", "Kalitka", "Kalitka Song"), namesFor(groups("кали")))
        assertEquals(listOf("Love Story", "Ловец снов"), namesFor(groups("lov")))
        assertEquals("КАЛИН", index.search(groups("калин")).text)
        assertEquals("LOV", index.search(groups("lov")).text)
    }

    @Test
    fun putsSongsWithLikelyWordFirst() {
        val names = listOf("Вальс", "Калина", "Калитка", "Лавка").map { Song(it, it, channelUrl = "") }
        val result = SongIndex(names).search(groups("ка"))
        assertEquals("КА", result.text)
        assertEquals(listOf("Калина", "Калитка", "Лавка"), result.songs.map(Song::name))

        val mostlyOther = listOf("Калина", "Лавка", "Лавина").map { Song(it, it, channelUrl = "") }
        assertEquals(
            listOf("Лавка", "Лавина", "Калина"),
            SongIndex(mostlyOther).search(groups("ка")).songs.map(Song::name),
        )
    }
}
