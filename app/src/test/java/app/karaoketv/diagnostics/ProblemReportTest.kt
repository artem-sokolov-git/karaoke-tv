/** Проверка ссылки на issue. */
package app.karaoketv.diagnostics

import java.net.URLDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val NETWORK_PROBLEM = """2026-12-23 10:00:00.000 I app: Запуск 0.3.0 (3)
2026-12-23 10:00:05.123 E youtube: Поиск «СЕКРЕТНЫЙ ЗАПРОС»: YouTube не ответил
    java.io.IOException: Response 403 for https://example.com/search?q=secret
    java.net.SocketException: Connection reset
2026-12-23 10:00:06.000 I youtube: Поиск «ДРУГОЙ ЗАПРОС»: песен 5 за 900 мс"""

private const val CRASH = """2026-12-23 11:00:00.000 E crash: Приложение упало в потоке main
    java.lang.IllegalStateException: No item
    	at androidx.compose.Something.run(Something.kt:10)
    	at app.karaoketv.ui.SearchScreenKt.rows(SearchScreen.kt:20)
    	... 12 more"""

class ProblemReportTest {
    @Test
    fun fillsFormFields() {
        val link = issueLink("0.3.0 (3)", "Box & TV, Android 9", "ERROR_CODE", journal = "")
        assertEquals(
            mapOf("template" to "problem.yml", "version" to "0.3.0 (3)", "device" to "Box & TV, Android 9", "problem" to "ERROR_CODE"),
            fields(link),
        )
    }

    @Test
    fun keepsCausesWithoutQueriesAndLinks() {
        assertEquals(
            """
            2026-12-23 10:00:05 youtube
            java.io.IOException: Response 403 for <url>
            java.net.SocketException: Connection reset
            2026-12-23 11:00:00 crash
            java.lang.IllegalStateException: No item
            at app.karaoketv.ui.SearchScreenKt.rows(SearchScreen.kt:20)
            """.trimIndent(),
            journalField("$NETWORK_PROBLEM\n$CRASH"),
        )
    }

    @Test
    fun keepsLastProblemOfEachArea() {
        val journal = journalField("$CRASH\n${NETWORK_PROBLEM.replace("Connection reset", "Old")}\n$NETWORK_PROBLEM")!!
        assertEquals(listOf("crash", "youtube"), journal.lines().filter { it.startsWith("2026") }.map { it.substringAfterLast(' ') })
        assertFalse("Old" in journal)
    }

    @Test
    fun hidesDeviceAddress() {
        assertEquals(
            "2026-12-23 11:00:00 player\njava.net.ConnectException: failed to connect to host/1.2.3.4 (port 443) after 10000ms",
            journalField(
                "2026-12-23 11:00:00.000 E player: Не играет\n    java.net.ConnectException: " +
                    "failed to connect to host/1.2.3.4 (port 443) from /2001:db8::7 (port 47046) after 10000ms",
            ),
        )
    }

    @Test
    fun dropsOldProblemsFirst() {
        val oldProblems = listOf("youtube", "channels", "player").joinToString("\n") { area ->
            "2026-12-23 09:00:00.000 E $area: Сбой\n" + List(6) { "    java.io.IOException: long reason $it" }.joinToString("\n")
        }
        val link = issueLink("0.3.0", "TV", "", "$oldProblems\n$CRASH")
        assertTrue(link.length <= 1_000)
        val journal = fields(link).getValue("journal")
        assertFalse("youtube" in journal)
        assertTrue("player" in journal)
        assertTrue(journal.endsWith("at app.karaoketv.ui.SearchScreenKt.rows(SearchScreen.kt:20)"))
    }

    @Test
    fun shortensSingleLongProblem() {
        val causes = List(40) { "    java.lang.IllegalStateException: reason $it" }.joinToString("\n")
        val link = issueLink("0.3.0", "TV", "", "2026-12-23 11:00:00.000 E crash: Упало\n$causes")
        assertTrue(link.length <= 1_000)
        val journal = fields(link).getValue("journal")
        assertTrue(journal.startsWith("2026-12-23 11:00:00 crash\njava.lang.IllegalStateException: reason 0"))
        assertFalse("reason 39" in journal)
    }

    private fun journalField(journal: String): String? = fields(issueLink("0.3.0", "TV", "", journal))["journal"]

    private fun fields(link: String): Map<String, String> =
        link.substringAfter('?').split('&').associate {
            it.substringBefore('=') to URLDecoder.decode(it.substringAfter('='), "UTF-8")
        }
}
