/** Сетевой слой для NewPipeExtractor на основе OkHttp. */
package app.karaoketv.youtube

import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException

private const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0"
private const val TOO_MANY_REQUESTS = 429

class HttpDownloader(private val client: OkHttpClient) : Downloader() {
    override fun execute(request: Request): Response {
        val httpRequest = okhttp3.Request.Builder()
            .url(request.url())
            .method(request.httpMethod(), request.dataToSend()?.toRequestBody())
            .header("User-Agent", USER_AGENT)
            .apply {
                request.headers().forEach { (name, values) ->
                    removeHeader(name)
                    values.forEach { value -> addHeader(name, value) }
                }
            }
            .build()

        return client.newCall(httpRequest).execute().use { response ->
            if (response.code == TOO_MANY_REQUESTS) {
                throw ReCaptchaException("YouTube ограничил число запросов", request.url())
            }
            Response(
                response.code,
                response.message,
                response.headers.toMultimap(),
                response.body.string(),
                response.request.url.toString(),
            )
        }
    }
}
