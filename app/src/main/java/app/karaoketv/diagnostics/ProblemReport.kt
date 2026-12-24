/** Ссылка на заполненный issue: форма описана в `.github/ISSUE_TEMPLATE/problem.yml`. */
package app.karaoketv.diagnostics

import java.net.URLEncoder

private const val NEW_ISSUE_URL = "https://github.com/artem-sokolov-git/karaoke-tv/issues/new?template=problem.yml"

/** Более длинная ссылка даёт слишком мелкий QR-код: телефон не прочитает его с дивана. */
private const val MAX_LINK_LENGTH = 1_000
private const val MAX_LINE_LENGTH = 160

private val ENTRY_START = Regex("""^(\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2})\.\d{3} ([IE]) (\w+): """)
private val URL = Regex("""https?://\S+""")
private val DEVICE_ADDRESS = Regex(""" from /\S+ \(port \d+\)""")

/** [problem] — ошибка, с которой человек пришёл; [journal] — конец журнала. */
fun issueLink(version: String, device: String, problem: String, journal: String): String {
    val link = NEW_ISSUE_URL + field("version", version) + field("device", device) + field("problem", problem)
    val entries = problemEntries(journal)
    return entries.indices.asSequence()
        .map { link + field("journal", entries.drop(it).flatten().joinToString("\n")) }
        .firstOrNull { it.length <= MAX_LINK_LENGTH }
        ?: (link + shortenedJournal(entries.lastOrNull().orEmpty(), MAX_LINK_LENGTH - link.length))
}

private fun shortenedJournal(lines: List<String>, maxLength: Int): String =
    lines.indices.reversed().asSequence()
        .map { field("journal", lines.take(it + 1).joinToString("\n")) }
        .firstOrNull { it.length <= maxLength }
        .orEmpty()

private fun field(name: String, value: String): String =
    if (value.isEmpty()) "" else "&$name=${URLEncoder.encode(value, "UTF-8")}"

/**
 * Issue публичный, а в тексте записей есть поисковые запросы и названия каналов,
 * поэтому от ошибки остаются только время, место и причины. Без интернета одна и та же ошибка
 * повторяется для каждого канала, поэтому из каждого места берётся только последняя.
 */
private fun problemEntries(journal: String): List<List<String>> {
    val entries = linkedMapOf<String, MutableList<String>>()
    var problemLines: MutableList<String>? = null
    for (line in journal.lines()) {
        val start = ENTRY_START.find(line)
        if (start != null) {
            val (time, level, area) = start.destructured
            problemLines = if (level == "E") mutableListOf("$time $area") else null
            if (problemLines != null) {
                entries.remove(area)
                entries[area] = problemLines
            }
        } else if (isCause(line)) {
            problemLines?.add(line.trim().replace(URL, "<url>").replace(DEVICE_ADDRESS, "").take(MAX_LINE_LENGTH))
        }
    }
    return entries.values.toList()
}

private fun isCause(line: String): Boolean {
    val text = line.trim()
    return text.isNotEmpty() && (!text.startsWith("at ") || "app.karaoketv" in text) && !text.startsWith("... ")
}
