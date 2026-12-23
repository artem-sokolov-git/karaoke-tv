/** Голосовой ввод: слушает через системную службу распознавания речи, без её собственного окна. */
package app.karaoketv.ui

import android.Manifest.permission.RECORD_AUDIO
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import app.karaoketv.diagnostics.Journal
import app.karaoketv.R

private const val SPEECH_LANGUAGE = "ru-RU"

enum class VoiceStatus(@StringRes val hint: Int) {
    IDLE(R.string.search_hint),
    LISTENING(R.string.voice_listening),
    NOT_HEARD(R.string.voice_not_heard),
    FORBIDDEN(R.string.voice_forbidden),
    UNAVAILABLE(R.string.voice_unavailable),
}

/** [onRecognized] получает варианты распознанного текста, начиная с самого вероятного. */
class VoiceInput(
    private val recognizer: SpeechRecognizer,
    private val onRecognized: (variants: List<String>) -> Unit,
) : RecognitionListener {
    var status by mutableStateOf(VoiceStatus.IDLE)
        private set

    init {
        recognizer.setRecognitionListener(this)
    }

    fun start() {
        recognizer.cancel()
        status = VoiceStatus.LISTENING
        recognizer.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, SPEECH_LANGUAGE),
        )
    }

    fun cancel() {
        if (status == VoiceStatus.LISTENING) recognizer.cancel()
        status = VoiceStatus.IDLE
    }

    fun forbid() {
        status = VoiceStatus.FORBIDDEN
    }

    override fun onResults(results: Bundle?) {
        if (status != VoiceStatus.LISTENING) return
        val variants = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
            .filter(String::isNotBlank)
        status = if (variants.isEmpty()) VoiceStatus.NOT_HEARD else VoiceStatus.IDLE
        if (variants.isNotEmpty()) onRecognized(variants)
    }

    override fun onError(error: Int) {
        Journal.event("voice", "Речь не распознана, код $error")
        if (status != VoiceStatus.LISTENING) return
        status = when (error) {
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> VoiceStatus.NOT_HEARD
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> VoiceStatus.FORBIDDEN
            else -> VoiceStatus.UNAVAILABLE
        }
    }

    override fun onReadyForSpeech(params: Bundle?) = Unit
    override fun onBeginningOfSpeech() = Unit
    override fun onRmsChanged(rmsdB: Float) = Unit
    override fun onBufferReceived(buffer: ByteArray?) = Unit
    override fun onEndOfSpeech() = Unit
    override fun onPartialResults(partialResults: Bundle?) = Unit
    override fun onEvent(eventType: Int, params: Bundle?) = Unit
}

/** Возвращает null, если устройство не распознаёт речь. */
@Composable
fun rememberVoiceInput(onRecognized: (variants: List<String>) -> Unit): VoiceInput? {
    val context = LocalContext.current
    val currentOnRecognized by rememberUpdatedState(onRecognized)
    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    } ?: return null
    DisposableEffect(recognizer) {
        onDispose(recognizer::destroy)
    }
    return remember(recognizer) { VoiceInput(recognizer) { currentOnRecognized(it) } }
}

/** Возвращает запуск [voiceInput], который при первом нажатии спрашивает доступ к микрофону. */
@Composable
fun rememberVoiceStart(voiceInput: VoiceInput): () -> Unit {
    val context = LocalContext.current
    val permissionRequest = rememberLauncherForActivityResult(RequestPermission()) { isGranted ->
        if (isGranted) voiceInput.start() else voiceInput.forbid()
    }
    return {
        if (context.canRecordAudio()) voiceInput.start() else permissionRequest.launch(RECORD_AUDIO)
    }
}

private fun Context.canRecordAudio() = checkSelfPermission(RECORD_AUDIO) == PERMISSION_GRANTED
