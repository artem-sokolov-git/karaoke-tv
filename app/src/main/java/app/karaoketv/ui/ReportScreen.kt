/** Экран «Сообщить о проблеме»: QR-код со ссылкой на заполненный issue. */
package app.karaoketv.ui

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.BuildConfig
import app.karaoketv.R
import app.karaoketv.diagnostics.Journal
import app.karaoketv.diagnostics.issueLink
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val QR_CODE_SIZE = 420.dp
private const val REPORT_CAPTION = "おしらせ"

/** [problem] — ошибка, показанная на экране; пустая, если человек пришёл с главного экрана. */
@Composable
fun ReportScreen(problem: String) {
    val sizePixels = with(LocalDensity.current) { QR_CODE_SIZE.roundToPx() }
    val qrCode by produceState<ImageBitmap?>(initialValue = null, problem, sizePixels) {
        value = withContext(Dispatchers.IO) {
            val link = issueLink(
                version = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                device = "${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}",
                problem = problem,
                journal = Journal.ending(),
            )
            qrCodeImage(link, sizePixels)
        }
    }
    val colors = LocalKaraokeColors.current
    Row(
        modifier = Modifier.fillMaxSize().background(colors.depth).padding(end = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoverStrip(REPORT_CAPTION)
        Box(modifier = Modifier.size(QR_CODE_SIZE).hardShadow(colors.cover, 7.dp).background(Color.White)) {
            qrCode?.let { Image(bitmap = it, contentDescription = stringResource(R.string.report_problem)) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.report_problem), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.report_steps), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.report_contents),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun qrCodeImage(text: String, sizePixels: Int): ImageBitmap {
    val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, sizePixels, sizePixels)
    val pixels = IntArray(matrix.width * matrix.height) { index ->
        val isDark = matrix.get(index % matrix.width, index / matrix.width)
        (if (isDark) Color.Black else Color.White).toArgb()
    }
    return Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888).asImageBitmap()
}
