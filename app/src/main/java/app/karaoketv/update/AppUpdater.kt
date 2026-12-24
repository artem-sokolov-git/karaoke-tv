/** Поиск нового выпуска на GitHub, загрузка APK и запуск системного установщика. */
package app.karaoketv.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import app.karaoketv.BuildConfig
import app.karaoketv.diagnostics.Journal
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

private const val LATEST_RELEASE_URL = "https://api.github.com/repos/artem-sokolov-git/karaoke-tv/releases/latest"
private const val APK_TYPE = "application/vnd.android.package-archive"
private const val BUFFER_BYTES = 64 * 1024

class AppUpdater(private val context: Context) {
    private val client = OkHttpClient()

    /** Null, если установлена последняя версия или GitHub не ответил. */
    suspend fun findNewRelease(): Release? = withContext(Dispatchers.IO) {
        try {
            val release = open(LATEST_RELEASE_URL).use { parseRelease(it.body.string()) }
            release?.takeIf { isNewer(it.version, BuildConfig.VERSION_NAME) }
                ?.also { Journal.event("update", "Доступна версия ${it.version}") }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            Journal.problem("update", "Не удалось узнать о новой версии", error)
            null
        }
    }

    suspend fun download(release: Release, onProgress: (percent: Int) -> Unit): File = withContext(Dispatchers.IO) {
        val folder = File(context.cacheDir, "updates")
        folder.deleteRecursively()
        folder.mkdirs()
        val apk = File(folder, "karaoke-tv-${release.version}.apk")
        open(release.apkUrl).use { response ->
            val totalBytes = response.body.contentLength()
            var loadedBytes = 0L
            apk.outputStream().use { output ->
                val input = response.body.byteStream()
                val buffer = ByteArray(BUFFER_BYTES)
                while (true) {
                    ensureActive()
                    val count = input.read(buffer)
                    if (count < 0) break
                    output.write(buffer, 0, count)
                    loadedBytes += count
                    if (totalBytes > 0) onProgress((loadedBytes * 100 / totalBytes).toInt())
                }
            }
        }
        Journal.event("update", "Версия ${release.version} загружена")
        apk
    }

    /** Подпись APK проверяет сам Android: чужой файл поверх приложения не установится. */
    fun openInstaller(apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, APK_TYPE)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun open(url: String): Response {
        val response = client.newCall(Request.Builder().url(url).build()).execute()
        if (!response.isSuccessful) {
            response.close()
            throw IOException("GitHub ответил ${response.code}")
        }
        return response
    }
}
