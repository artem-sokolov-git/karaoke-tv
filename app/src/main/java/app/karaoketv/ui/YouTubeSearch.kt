/** Поиск на YouTube для общей строки поиска: подсказки к группам букв и песни по точному тексту. */
package app.karaoketv.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.karaoketv.diagnostics.Journal
import app.karaoketv.search.SongIndex
import app.karaoketv.search.possibleLetters
import app.karaoketv.search.hasGroups
import app.karaoketv.search.typedReading
import app.karaoketv.youtube.FoundSong
import app.karaoketv.youtube.findSongs
import app.karaoketv.youtube.suggestSongs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val TYPING_PAUSE_MILLISECONDS = 500L
private const val BEGINNING_LENGTH = 5
private const val BEGINNING_GUESSES = 12
private const val WHOLE_TEXT_GUESSES = 4

sealed interface YouTubeResults {
    data object Searching : YouTubeResults
    data object Failed : YouTubeResults
    data class Suggestions(val texts: List<String>) : YouTubeResults
    data class Songs(val songs: List<FoundSong>) : YouTubeResults
}

/** Живёт дольше экрана: после песни возвращаются те же результаты. */
class YouTubeSearch {
    private class Loaded(val query: String, val results: YouTubeResults)

    private var loaded by mutableStateOf<Loaded?>(null)
    private val suggestionsByGuess = mutableMapOf<String, List<String>>()

    /** Пока новые подсказки загружаются, остаются подходящие из прежних. */
    fun resultsFor(query: String): YouTubeResults {
        val lastLoaded = loaded ?: return YouTubeResults.Searching
        if (lastLoaded.query == query) return lastLoaded.results
        val lastSuggestions = (lastLoaded.results as? YouTubeResults.Suggestions)?.texts.orEmpty()
        val fitting = if (hasGroups(query)) fitting(lastSuggestions, query) else emptyList()
        return if (fitting.isEmpty()) YouTubeResults.Searching else YouTubeResults.Suggestions(fitting)
    }

    suspend fun load(query: String, songs: SongIndex) {
        if (loaded?.query == query && loaded?.results != YouTubeResults.Failed) return
        delay(TYPING_PAUSE_MILLISECONDS)
        val results = if (hasGroups(query)) {
            suggestions(query, songs)?.let(YouTubeResults::Suggestions)
        } else {
            val startedAt = System.currentTimeMillis()
            resultOrNull("Поиск «$query»") { findSongs(query) }?.let { songs ->
                Journal.event("youtube", "Поиск «$query»: песен ${songs.size} за ${System.currentTimeMillis() - startedAt} мс")
                YouTubeResults.Songs(songs)
            }
        }
        loaded = Loaded(query, results ?: YouTubeResults.Failed)
    }

    /**
     * YouTube ограничивает частые запросы, поэтому много вариантов проверяется только для начала текста:
     * эти подсказки запоминаются и дальше отбираются без интернета.
     */
    private suspend fun suggestions(query: String, songs: SongIndex): List<String>? {
        val guesses = withContext(Dispatchers.Default) {
            val wholeText = songs.guesser.guesses(query, WHOLE_TEXT_GUESSES)
            (wholeText + songs.guesser.guesses(query.take(BEGINNING_LENGTH), BEGINNING_GUESSES)).distinct()
        }
        val newGuesses = guesses.filter { it !in suggestionsByGuess }
        // Если YouTube отказал на первый запрос, остальные только продлят запрет.
        if (newGuesses.isNotEmpty() && loadSuggestions(newGuesses.first())) {
            coroutineScope { newGuesses.drop(1).map { async { loadSuggestions(it) } }.awaitAll() }
        }
        val answers = guesses.mapNotNull(suggestionsByGuess::get)
        val fittingTexts = fitting(answers.flatten().distinct(), query)
        Journal.event(
            "youtube",
            "Подсказки к «${readable(query)}»: новых запросов ${newGuesses.size}, подошло ${fittingTexts.size}, " +
                "варианты ${guesses.joinToString()}",
        )
        return if (answers.isEmpty()) null else fittingTexts
    }

    private suspend fun loadSuggestions(guess: String): Boolean {
        suggestionsByGuess[guess] = resultOrNull("Подсказки «$guess»") { suggestSongs(guess) } ?: return false
        return true
    }

    private fun fitting(texts: List<String>, query: String): List<String> =
        texts.filter { typedReading(it, query) != null }

    /** Группа букв в журнале выглядит как [абвг]. */
    private fun readable(query: String): String = query.map { sign ->
        possibleLetters(sign).let { if (it.length > 1) "[$it]" else it }
    }.joinToString("")

    private suspend fun <T> resultOrNull(request: String, load: suspend () -> T): T? = try {
        load()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (error: Exception) {
        Journal.problem("youtube", "$request: YouTube не ответил", error)
        null
    }
}
