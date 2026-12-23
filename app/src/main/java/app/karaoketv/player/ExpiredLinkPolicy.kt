/** Повторы загрузки: отклонённую ссылку повторять бесполезно, нужна новая. */
package app.karaoketv.player

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy.LoadErrorInfo

private const val FORBIDDEN = 403

@OptIn(UnstableApi::class)
class ExpiredLinkPolicy : DefaultLoadErrorHandlingPolicy() {
    override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorInfo): Long {
        val error = loadErrorInfo.exception
        val isLinkRejected = error is InvalidResponseCodeException && error.responseCode == FORBIDDEN
        return if (isLinkRejected) C.TIME_UNSET else super.getRetryDelayMsFor(loadErrorInfo)
    }
}
