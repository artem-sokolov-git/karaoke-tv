/** Набор группами букв, как на кнопочном телефоне: одно нажатие означает любую букву группы. */
package app.karaoketv.search

val RUSSIAN_GROUPS = listOf("абвг", "дежз", "ийкл", "мноп", "рсту", "фхцч", "шщъы", "ьэюя")
val LATIN_GROUPS = listOf("abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz")

private const val FIRST_SIGN = '①'
private val LETTER_GROUPS = RUSSIAN_GROUPS + LATIN_GROUPS
private val LATIN_LETTERS = 'a'..'z'
private val GROUP_SOUNDINGS = LETTER_GROUPS.map(::letterSoundings)

/** Знак, которым нажатие группы хранится в строке поиска среди обычных букв. */
fun groupSign(group: String): Char = FIRST_SIGN + LETTER_GROUPS.indexOf(group)

/** Буквы, которые мог означать знак строки поиска. */
fun possibleLetters(sign: Char): String = groupIndex(sign)?.let(LETTER_GROUPS::get) ?: sign.toString()

fun hasGroups(query: String): Boolean = query.any { groupIndex(it) != null }

private fun hasLatinGroups(queryWord: String): Boolean =
    queryWord.any { sign -> groupIndex(sign)?.let { it >= RUSSIAN_GROUPS.size } == true }

/** Слово названия, подготовленное к сравнению с набранными группами. */
class GroupedWord(private val word: String, private val latinSounding: String) {
    private val isLatin = word.any { it in LATIN_LETTERS }

    /** Начало слова, если оно состоит из набранных букв, иначе null. */
    fun readingByLetters(queryWord: String): String? = word.take(queryWord.length).takeIf { matchesLetters(queryWord) }

    /** Начало слова набранными буквами, если оно только звучит так же, иначе null. */
    fun readingBySound(queryWord: String): String? =
        if (isLatin || hasLatinGroups(queryWord)) soundingReading(latinSounding, queryWord) else null

    private fun matchesLetters(queryWord: String): Boolean =
        queryWord.length <= word.length && queryWord.indices.all { position ->
            val group = groupIndex(queryWord[position])
            if (group == null) word[position] == queryWord[position] else word[position] in LETTER_GROUPS[group]
        }
}

/** Русская буква может звучать как несколько латинских, поэтому проверяются все места, где она могла закончиться. */
private fun soundingReading(latinSounding: String, queryWord: String): String? {
    var readings = mapOf(0 to "")
    for (sign in queryWord) {
        val soundings = groupIndex(sign)?.let(GROUP_SOUNDINGS::get) ?: letterSoundings(sign.toString())
        val longerReadings = mutableMapOf<Int, String>()
        for ((end, reading) in readings) {
            for ((letter, letterSounding) in soundings) {
                val isMisplaced = letterSounding.isEmpty() && !canBeSilent(letter, reading)
                if (!isMisplaced && latinSounding.startsWith(letterSounding, end)) {
                    longerReadings.putIfAbsent(end + letterSounding.length, reading + letter)
                }
            }
        }
        if (longerReadings.isEmpty()) return null
        readings = longerReadings
    }
    return readings.values.first()
}

/** В латинском слове нет знаков, но русский «ь» после согласной мог быть набран: «рамиль» для Ramil. */
private fun canBeSilent(letter: Char, reading: String): Boolean =
    letter == 'ь' && reading.isNotEmpty() && reading.last() !in "аеиоуыэюяьй"

private fun letterSoundings(letters: String): List<Pair<Char, String>> = letters.map { it to sounding(it.toString()) }

private fun groupIndex(sign: Char): Int? = (sign - FIRST_SIGN).takeIf { it in LETTER_GROUPS.indices }
