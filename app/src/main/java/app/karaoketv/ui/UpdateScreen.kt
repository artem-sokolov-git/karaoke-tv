/** Экран новой версии: что изменилось, загрузка и установка. */
package app.karaoketv.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.karaoketv.BuildConfig
import app.karaoketv.R
import app.karaoketv.diagnostics.Journal
import app.karaoketv.update.AppUpdater
import app.karaoketv.update.Release
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val BUTTON_WIDTH = 200.dp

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

    // Единственная кнопка получает фокус ещё при смене экрана и не успевает это показать.
    LaunchedEffect(Unit) {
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

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 48.dp, vertical = 27.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.update_title, release.version), style = MaterialTheme.typography.headlineMedium)
        Text(
            text = stringResource(R.string.update_installed, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = release.notes,
            style = MaterialTheme.typography.titleMedium,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = when (val shownState = state) {
                is UpdateState.Waiting -> stringResource(shownState.hint)
                is UpdateState.Downloading -> stringResource(R.string.update_downloading, shownState.percent)
            },
            style = MaterialTheme.typography.bodyLarge,
        )
        KeyboardKey(
            text = stringResource(R.string.update_install),
            width = BUTTON_WIDTH,
            modifier = Modifier.focusRequester(buttonFocus),
            onClick = ::update,
        )
    }
}
