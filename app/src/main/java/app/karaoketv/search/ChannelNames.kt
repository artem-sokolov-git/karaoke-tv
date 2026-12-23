/** Отбор каналов, в названии которых есть набранный текст. */
package app.karaoketv.search

private const val KARAOKE = "karaoke"

/** Слово «караоке» в запросе не учитывается: оно может стоять в названии с любой стороны. */
fun isChannelNameMatching(name: String, query: String): Boolean =
    soundingText(name).contains(soundingText(query).replace(KARAOKE, ""))

fun mentionsKaraoke(query: String): Boolean = KARAOKE in soundingText(query)

private fun soundingText(text: String): String = words(text).joinToString("", transform = ::sounding)
