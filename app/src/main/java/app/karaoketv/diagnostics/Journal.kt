/**
 * Журнал приложения: события и ошибки пишутся в файл на устройстве, чтобы разбирать сбой после того, как он случился.
 * Последние ошибки попадают в QR-код «Сообщить о проблеме».
 */
package app.karaoketv.diagnostics

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

private const val TAG = "KaraokeTV"
private const val FILE_NAME = "journal.txt"
private const val OLD_FILE_NAME = "journal.old.txt"
private const val MAX_FILE_BYTES = 1_000_000L
private const val MAX_TRACE_LINES = 40
private const val ENDING_BYTES = 64_000L

object Journal {
    private val writer = Executors.newSingleThreadExecutor { Thread(it, "journal").apply { isDaemon = true } }
    private val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ROOT)
    private var file: File? = null

    /** Записывает и падение приложения: обычные записи не успели бы сохраниться. */
    fun start(context: Context, version: String) {
        val directory = context.getExternalFilesDir(null) ?: context.filesDir
        file = File(directory, FILE_NAME)
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            save(line('E', "crash", "Приложение упало в потоке ${thread.name}", error))
            previousHandler?.uncaughtException(thread, error)
        }
        event("app", "Запуск $version, ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}")
    }

    fun event(area: String, text: String) = write('I', area, text, error = null)

    fun problem(area: String, text: String, error: Throwable? = null) = write('E', area, text, error)

    /** Последние записи журнала, в том числе сделанные до перезапуска приложения. */
    @Synchronized
    fun ending(): String {
        val journalFile = file ?: return ""
        return try {
            journalFile.inputStream().use {
                it.channel.position((journalFile.length() - ENDING_BYTES).coerceAtLeast(0))
                it.readBytes().decodeToString()
            }
        } catch (error: IOException) {
            Log.w(TAG, "Не удалось прочитать журнал", error)
            ""
        }
    }

    private fun write(level: Char, area: String, text: String, error: Throwable?) {
        val line = line(level, area, text, error)
        Log.println(if (level == 'E') Log.WARN else Log.INFO, TAG, line)
        writer.execute { save(line) }
    }

    private fun line(level: Char, area: String, text: String, error: Throwable?): String {
        val time = synchronized(timeFormat) { timeFormat.format(Date()) }
        val trace = error?.let(::details)?.joinToString("\n") { "    $it" }
        return listOfNotNull("$time $level $area: $text", trace).joinToString("\n")
    }

    /** У сетевых ошибок причина видна по цепочке сообщений, стек только загромождает журнал. */
    private fun details(error: Throwable): List<String> =
        if (error is IOException) {
            generateSequence(error, Throwable::cause).map { "${it.javaClass.name}: ${it.message}" }.toList()
        } else {
            error.stackTraceToString().lines().take(MAX_TRACE_LINES)
        }

    /** Старая половина журнала хранится в соседнем файле, поэтому он не растёт бесконечно. */
    @Synchronized
    private fun save(line: String) {
        val journalFile = file ?: return
        try {
            if (journalFile.length() > MAX_FILE_BYTES) journalFile.renameTo(File(journalFile.parentFile, OLD_FILE_NAME))
            journalFile.appendText(line + "\n")
        } catch (error: Exception) {
            Log.w(TAG, "Не удалось записать журнал", error)
        }
    }
}
