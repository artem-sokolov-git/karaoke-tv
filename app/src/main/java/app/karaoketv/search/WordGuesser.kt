/** Угадывает слова, набранные группами букв, по буквосочетаниям из названий песен. */
package app.karaoketv.search

import kotlin.math.ln

private const val WORD_START = "^^"
private const val WORD_END = '$'
private const val KEPT_GUESSES = 200
private const val EXPECTED_LETTERS = 50
private const val PAIR_WEIGHT = 3

/** [words] — слова известных названий: какие буквы в них идут подряд, такие вероятны и в новых. */
class WordGuesser(words: List<String>) {
    private class Guess(val text: String, val likelihood: Double)

    private val counts = HashMap<String, Int>()

    init {
        for (word in words) {
            val letters = WORD_START + word + WORD_END
            for (end in WORD_START.length until letters.length) {
                val triple = letters.substring(end - 2, end + 1)
                listOf(triple, triple.dropLast(1) + ANY, triple.drop(1), triple[1].toString() + ANY)
                    .forEach { counts.merge(it, 1, Int::plus) }
            }
        }
    }

    /** Самые вероятные прочтения набранного, лучшие впереди. */
    fun guesses(query: String, count: Int): List<String> {
        var guesses = listOf(Guess("", 0.0))
        for (sign in words(query).joinToString(" ")) {
            guesses = guesses
                .flatMap { guess ->
                    val start = (WORD_START + guess.text.substringAfterLast(' ')).takeLast(WORD_START.length)
                    possibleLetters(sign).map { letter ->
                        val next = if (letter == ' ') WORD_END else letter
                        Guess(guess.text + letter, guess.likelihood + likelihood(start, next))
                    }
                }
                .sortedByDescending(Guess::likelihood)
                .take(KEPT_GUESSES)
        }
        return guesses.take(count).map(Guess::text)
    }

    /** Редкую тройку букв уточняет пара: иначе незнакомое сочетание считалось бы невозможным. */
    private fun likelihood(start: String, next: Char): Double {
        val previous = start.last().toString()
        val pair = (count(previous + next) + 1.0 / EXPECTED_LETTERS) / (count(previous + ANY) + 1)
        return ln((count(start + next) + PAIR_WEIGHT * pair) / (count(start + ANY) + PAIR_WEIGHT))
    }

    private fun count(letters: String): Int = counts[letters] ?: 0

    private companion object {
        const val ANY = '*'
    }
}
