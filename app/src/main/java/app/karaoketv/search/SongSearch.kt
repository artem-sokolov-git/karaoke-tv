/** Поиск песен по началу слов; русскими буквами находятся и латинские названия. */
package app.karaoketv.search

import app.karaoketv.storage.Song

private const val UNKNOWN_LETTER = "•"

/** [text] — набранное так, как его показать: вместо групп букв стоит самое вероятное слово. */
data class SearchResult(val text: String, val songs: List<Song>)

/** Пока песни не готовы, вместо набранных групп стоят точки. */
fun unknownResult(query: String): SearchResult {
    val text = query.map { if (hasGroups(it.toString())) UNKNOWN_LETTER else it.toString() }.joinToString("")
    return SearchResult(text, songs = emptyList())
}

/** Слова названий готовятся заранее, чтобы поиск не тормозил при вводе каждой буквы. Найденное идёт в порядке [songs]. */
class SongIndex(songs: List<Song>) {
    private class IndexedSong(val song: Song) {
        val words = words(song.name)
        val soundingWords = words.map(::sounding)
        val groupedWords = words.zip(soundingWords, ::GroupedWord)
    }

    private class GroupMatch(val song: Song, reading: GroupReading) {
        val readings = reading.words
        val isBySound = reading.isBySound
    }

    private val indexedSongs = songs.map(::IndexedSong)
    val isEmpty = songs.isEmpty()
    val guesser by lazy { WordGuesser(indexedSongs.flatMap(IndexedSong::words)) }

    fun search(query: String): SearchResult = when {
        query.isBlank() -> SearchResult(query, songs = emptyList())
        hasGroups(query) -> searchByGroups(query)
        else -> SearchResult(query, find(query))
    }

    /** Выбирает первый вариант распознанной речи, по которому есть песни, иначе самый вероятный. */
    fun bestQuery(variants: List<String>): String =
        variants.firstOrNull { find(it).isNotEmpty() } ?: variants.first()

    private fun find(query: String): List<Song> {
        val queryWords = words(query)
        val soundingQueryWords = queryWords.map(::sounding)
        return indexedSongs
            .filter {
                startsWithAll(it.words, queryWords) || startsWithAll(it.soundingWords, soundingQueryWords)
            }
            .map(IndexedSong::song)
    }

    /**
     * Сначала идут песни, в названии которых есть сами набранные буквы, затем похожие по звучанию.
     * В обеих частях первыми стоят песни со словами, показанными в [SearchResult.text].
     */
    private fun searchByGroups(query: String): SearchResult {
        val queryWords = words(query)
        val (letterMatches, soundMatches) = indexedSongs
            .mapNotNull { indexedSong ->
                groupReading(indexedSong.groupedWords, queryWords)?.let { GroupMatch(indexedSong.song, it) }
            }
            .partition { !it.isBySound }
        val likelyWords = likelyWords(queryWords, letterMatches.ifEmpty { soundMatches })
        val lastSpace = if (query.endsWith(' ')) " " else ""
        return SearchResult(
            text = likelyWords.joinToString(" ").uppercase() + lastSpace,
            songs = (likelyFirst(letterMatches, likelyWords) + likelyFirst(soundMatches, likelyWords))
                .map(GroupMatch::song),
        )
    }

    private fun likelyWords(queryWords: List<String>, matches: List<GroupMatch>): List<String> =
        queryWords.mapIndexed { position, queryWord ->
            val counts = matches.flatMap { it.readings[position].distinct() }.groupingBy { it }.eachCount()
            counts.maxByOrNull { it.value }?.key ?: UNKNOWN_LETTER.repeat(queryWord.length)
        }

    private fun likelyFirst(matches: List<GroupMatch>, likelyWords: List<String>): List<GroupMatch> {
        val (likely, other) = matches.partition { match ->
            likelyWords.indices.all { likelyWords[it] in match.readings[it] }
        }
        return likely + other
    }
}

/** [words] — для каждого набранного слова подходящие начала слов названия. */
private class GroupReading(val words: List<List<String>>, val isBySound: Boolean)

private fun groupReading(nameWords: List<GroupedWord>, queryWords: List<String>): GroupReading? {
    var isBySound = false
    val readings = queryWords.map { queryWord ->
        nameWords.mapNotNull { it.readingByLetters(queryWord) }.ifEmpty {
            isBySound = true
            nameWords.mapNotNull { it.readingBySound(queryWord) }.ifEmpty { return null }
        }
    }
    return GroupReading(readings, isBySound)
}

/** Как читается набранный [query], если имелось в виду это название; null, если название не подходит. */
fun typedReading(name: String, query: String): String? {
    val nameWords = words(name).map { GroupedWord(it, sounding(it)) }
    return groupReading(nameWords, words(query))?.words?.joinToString(" ") { it.first() }
}

private fun startsWithAll(nameWords: List<String>, queryWords: List<String>): Boolean =
    queryWords.all { queryWord -> nameWords.any { it.startsWith(queryWord) } }
