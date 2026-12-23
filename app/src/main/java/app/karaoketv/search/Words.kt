/** Сравнение названий: слова без знаков и единое звучание русских и латинских букв. */
package app.karaoketv.search

private val APOSTROPHES = Regex("['’ʼ]")
private val WORD_SEPARATORS = Regex("""[^\p{L}\p{N}]+""")

private val LATIN_LETTERS = mapOf(
    'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d", 'е' to "e", 'ж' to "zh", 'з' to "z",
    'и' to "i", 'й' to "y", 'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n", 'о' to "o", 'п' to "p",
    'р' to "r", 'с' to "s", 'т' to "t", 'у' to "u", 'ф' to "f", 'х' to "h", 'ц' to "ts", 'ч' to "ch",
    'ш' to "sh", 'щ' to "sch", 'ъ' to "", 'ы' to "y", 'ь' to "", 'э' to "e", 'ю' to "yu", 'я' to "ya",
)

fun words(text: String): List<String> = text.lowercase()
    .replace('ё', 'е')
    .replace(APOSTROPHES, "")
    .split(WORD_SEPARATORS)
    .filter(String::isNotEmpty)

/** Сводит русское и латинское написание к одному: «джони» и JONY, «халиб» и Khalib. */
fun sounding(word: String): String = word
    .map { LATIN_LETTERS[it] ?: it.toString() }
    .joinToString("")
    .replace("kh", "h")
    .replace("j", "dzh")
    .replace('y', 'i')
