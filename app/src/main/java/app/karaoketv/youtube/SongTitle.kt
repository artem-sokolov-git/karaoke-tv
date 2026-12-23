/** Отбор караоке по названию видео и очистка названия песни. */
package app.karaoketv.youtube

private const val MINUS = """(?:минус|мінус|minus)\p{L}*"""
private const val KARAOKE_MARK = """(?<!\p{L})(?:(?:кавер|cover)\s*$MINUS|$MINUS|караоке|karaoke)"""

private val HASHTAG = Regex("""#[\p{L}\p{N}_]+""")
private val SING_TO_BEAT = ignoringCase("""\[?\s*пой под бит.*""")
private val MARK_IN_BRACKETS = ignoringCase("""[(\[][^()\[\]]*$KARAOKE_MARK[^()\[\]]*[)\]]""")
private val MARK_AT_START = ignoringCase("""^\s*(?:караоке|karaoke)\s*[|:•–—-]\s*(?=\S)""")
private val MARK_AFTER_NAME = ignoringCase("""^(.+?(?:\s[-–—]\s|[|•]).+?)$KARAOKE_MARK.*$""")
private val NOT_KARAOKE = ignoringCase("""стрим|stream|обзор|review|(?:кавер|cover)(?!\s*$MINUS)""")
private val SQUARE_BRACKETS = Regex("""\[[^\[\]]*]""")
private val NAME_SEPARATOR = Regex("""\s[-–—/]\s|[|•]""")
private val SPACES = Regex("""\s+""")
private val EDGE_SEPARATORS = charArrayOf(' ', '|', '/', '•', '-', '–', '—', ',', ':')

private fun ignoringCase(pattern: String) = Regex(pattern, RegexOption.IGNORE_CASE)

/** Возвращает название песни или null, если видео не похоже на караоке. */
fun songName(videoTitle: String): String? {
    val title = videoTitle.replace(HASHTAG, "")
    val unbracketed = title.replace(SING_TO_BEAT, "").replace(MARK_IN_BRACKETS, ::labelWithVoice)
    val hasClearMark = SING_TO_BEAT.containsMatchIn(title) || MARK_IN_BRACKETS.containsMatchIn(title)
    val hasPlainMark = MARK_AT_START.containsMatchIn(title) || MARK_AFTER_NAME.containsMatchIn(title)
    if (!hasClearMark && (!hasPlainMark || NOT_KARAOKE.containsMatchIn(title))) return null

    return withoutMarkAfterName(unbracketed.replace(MARK_AT_START, ""))
        .replace(SQUARE_BRACKETS, " ")
        .replace(SPACES, " ")
        .trim(*EDGE_SEPARATORS)
        .ifEmpty { null }
}

/** Метка с плюсом остаётся: она отличает запись с голосом от минусовки той же песни. */
private fun labelWithVoice(label: MatchResult): String = if ('+' in label.value) label.value else " "

/** Из «Песня | Исполнитель | Золотой хит караоке» убирает всю последнюю часть, а не только слово «караоке». */
private fun withoutMarkAfterName(title: String): String {
    if (MARK_IN_BRACKETS.containsMatchIn(title)) return title
    val beforeMark = MARK_AFTER_NAME.find(title)?.groupValues?.get(1) ?: return title
    val beforeLastPart = beforeMark.substringBeforeLast('|')
    return if (NAME_SEPARATOR.containsMatchIn(beforeLastPart)) beforeLastPart else beforeMark
}
