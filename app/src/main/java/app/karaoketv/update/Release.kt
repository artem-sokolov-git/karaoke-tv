/** Выпуск приложения: разбор ответа GitHub и сравнение версий. */
package app.karaoketv.update

import com.grack.nanojson.JsonObject
import com.grack.nanojson.JsonParser

private const val APK_EXTENSION = ".apk"

/** [notes] — что изменилось, по пункту на строку. */
data class Release(val version: String, val notes: String, val apkUrl: String)

/** Null, если в выпуске нет APK. */
fun parseRelease(json: String): Release? {
    val release = JsonParser.`object`().from(json)
    val apk = release.getArray("assets").filterIsInstance<JsonObject>()
        .firstOrNull { it.getString("name").endsWith(APK_EXTENSION) }
        ?: return null
    return Release(
        version = release.getString("tag_name").removePrefix("v"),
        notes = readableNotes(release.getString("body").orEmpty()),
        apkUrl = apk.getString("browser_download_url"),
    )
}

fun isNewer(version: String, installedVersion: String): Boolean {
    val numbers = versionNumbers(version)
    val installedNumbers = versionNumbers(installedVersion)
    val firstDifference = (0 until maxOf(numbers.size, installedNumbers.size))
        .map { numbers.getOrElse(it) { 0 } - installedNumbers.getOrElse(it) { 0 } }
        .firstOrNull { it != 0 }
    return firstDifference != null && firstDifference > 0
}

private fun versionNumbers(version: String): List<Int> = version.split('.').map { it.toIntOrNull() ?: 0 }

private fun readableNotes(markdown: String): String =
    markdown.lines()
        .map { it.trim().replace("**", "").replace(Regex("^[-*] "), "• ") }
        .filter(String::isNotEmpty)
        .joinToString("\n")
