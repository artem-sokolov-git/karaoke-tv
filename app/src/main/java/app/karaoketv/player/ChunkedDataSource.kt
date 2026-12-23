/** Загрузка потока частями: длинные запросы YouTube отдаёт медленно. */
package app.karaoketv.player

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener

private const val CHUNK_BYTES = 10L * 1024 * 1024
private const val CONTENT_LENGTH_PARAMETER = "clen"

@OptIn(UnstableApi::class)
class ChunkedDataSource(private val upstream: DataSource) : DataSource {
    private lateinit var request: DataSpec
    private var readBytes = 0L
    private var remainingBytes = 0L
    private var remainingChunkBytes = 0L
    private var isChunked = false

    override fun open(dataSpec: DataSpec): Long {
        request = dataSpec
        readBytes = 0L
        val contentLength = dataSpec.uri.getQueryParameter(CONTENT_LENGTH_PARAMETER)?.toLongOrNull()
        isChunked = contentLength != null && contentLength > dataSpec.position
        if (!isChunked) return upstream.open(dataSpec)

        val availableBytes = checkNotNull(contentLength) - dataSpec.position
        remainingBytes = if (dataSpec.length == C.LENGTH_UNSET.toLong()) {
            availableBytes
        } else {
            minOf(dataSpec.length, availableBytes)
        }
        val totalBytes = remainingBytes
        openNextChunk()
        return totalBytes
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (!isChunked) return upstream.read(buffer, offset, length)
        if (length == 0) return 0
        if (remainingBytes == 0L) return C.RESULT_END_OF_INPUT
        if (remainingChunkBytes == 0L) {
            upstream.close()
            openNextChunk()
        }

        val count = upstream.read(buffer, offset, minOf(length.toLong(), remainingChunkBytes).toInt())
        if (count != C.RESULT_END_OF_INPUT) {
            readBytes += count
            remainingBytes -= count
            remainingChunkBytes -= count
        }
        return count
    }

    override fun close() = upstream.close()

    override fun getUri(): Uri? = upstream.uri

    override fun getResponseHeaders(): Map<String, List<String>> = upstream.responseHeaders

    override fun addTransferListener(transferListener: TransferListener) =
        upstream.addTransferListener(transferListener)

    private fun openNextChunk() {
        remainingChunkBytes = minOf(CHUNK_BYTES, remainingBytes)
        upstream.open(request.subrange(readBytes, remainingChunkBytes))
    }
}
