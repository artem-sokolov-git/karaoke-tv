/** Экран новой версии: что изменилось, загрузка и установка. */
package app.karaoketv.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.BuildConfig
import app.karaoketv.R
import app.karaoketv.diagnostics.Journal
import app.karaoketv.update.AppUpdater
import app.karaoketv.update.Release
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val BUTTON_WIDTH = 220.dp
private val BUTTON_HEIGHT = 48.dp
private val COVER_SIZE = 210.dp
private val BAR_BORDER_WIDTH = 3.dp
private val BAR_EDGE_WIDTH = 6.dp
private const val UPDATE_CAPTION = "新発売"

private sealed interface UpdateState {
    data class Waiting(@StringRes val hint: Int) : UpdateState
    data class Downloading(val percent: Int) : UpdateState
}

@Composable
fun UpdateScreen(release: Release, updater: AppUpdater) {
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Waiting(R.string.update_hint)) }
    val buttonFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    // Кнопка исчезает на время загрузки, а при смене экрана получает фокус раньше, чем может это показать.
    val isDownloading = state is UpdateState.Downloading
    LaunchedEffect(isDownloading) {
        if (isDownloading) return@LaunchedEffect
        withFrameNanos {}
        focusManager.clearFocus()
        buttonFocus.requestFocus()
    }

    fun update() {
        if (state is UpdateState.Downloading) return
        state = UpdateState.Downloading(percent = 0)
        scope.launch {
            val hint = try {
                updater.openInstaller(updater.download(release) { state = UpdateState.Downloading(it) })
                R.string.update_confirm
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Journal.problem("update", "Не удалось обновить до ${release.version}", error)
                R.string.update_failed
            }
            state = UpdateState.Waiting(hint)
        }
    }

    val colors = LocalKaraokeColors.current
    Row(modifier = Modifier.fillMaxSize().landscapeBackground(colors)) {
        CoverStrip(UPDATE_CAPTION)
        CompositionLocalProvider(LocalContentColor provides colors.ink) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 32.dp, end = 48.dp, top = 27.dp, bottom = 27.dp)
                    .paperCard(colors)
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ReleaseNotes(release, modifier = Modifier.weight(1f))
                Text(
                    text = when (val shownState = state) {
                        is UpdateState.Waiting -> stringResource(shownState.hint)
                        is UpdateState.Downloading -> stringResource(R.string.update_downloading, shownState.percent)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                when (val shownState = state) {
                    is UpdateState.Downloading -> DownloadBar(shownState.percent)
                    is UpdateState.Waiting -> KeyboardKey(
                        text = stringResource(R.string.update_install),
                        width = BUTTON_WIDTH,
                        height = BUTTON_HEIGHT,
                        modifier = Modifier.focusRequester(buttonFocus),
                        onClick = ::update,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReleaseNotes(release: Release, modifier: Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.update_title, release.version), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = stringResource(R.string.update_installed, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = release.notes,
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
        Image(
            painter = painterResource(R.drawable.cover_recent),
            contentDescription = null,
            modifier = Modifier.size(COVER_SIZE),
        )
    }
}

@Composable
private fun DownloadBar(percent: Int) {
    val colors = LocalKaraokeColors.current
    val shape = RoundedCornerShape(CORNER_RADIUS)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(BUTTON_HEIGHT)
            .clip(shape)
            .border(BAR_BORDER_WIDTH, colors.ink, shape),
    ) {
        val loadedWidth = size.width * percent / 100
        drawRect(colors.haze)
        drawRect(colors.cover, size = size.copy(width = loadedWidth))
        drawRect(colors.selected, topLeft = Offset(loadedWidth, 0f), size = size.copy(width = BAR_EDGE_WIDTH.toPx()))
    }
}
