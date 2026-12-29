/** Экран песни: загрузка, видео на весь экран и управление пультом. */
package app.karaoketv.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.ui.PlayerView
import app.karaoketv.R
import app.karaoketv.diagnostics.Journal
import app.karaoketv.player.ORIGINAL_SPEED_PERCENT
import app.karaoketv.player.PITCH_RANGE
import app.karaoketv.player.SPEED_PERCENT_RANGE
import app.karaoketv.player.SPEED_STEP_PERCENT
import app.karaoketv.player.SongPlayer
import app.karaoketv.storage.Channel
import app.karaoketv.storage.Settings
import app.karaoketv.youtube.SongStreamLoader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.exceptions.ContentNotAvailableException
import java.io.IOException

/** Видео 4:3 и близкие к нему форматы. */
private const val MAX_TELEVISION_RATIO = 1.5f
private const val MAX_LINK_RELOADS = 3
private const val ERROR_DISPLAY_MILLISECONDS = 4_000L
private const val HINT_DISPLAY_MILLISECONDS = 8_000L

/** К третьей песне кнопки уже знакомы, дальше подсказка видна только на паузе. */
private const val SONGS_WITH_HINT = 3

private val SCREEN_SIDE = 48.dp
private val SCREEN_TOP = 27.dp
private val LABELS_SPACING = 20.dp

/** Пока очередь открыта, этими кнопками управляют списком, а не песней. */
private val LIST_KEYS = setOf(
    Key.DirectionUp,
    Key.DirectionDown,
    Key.DirectionLeft,
    Key.DirectionRight,
    Key.DirectionCenter,
    Key.Enter,
)

private val NETWORK_ERRORS = setOf(
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
)

/** Что сказать человеку; [code] — техническое название ошибки, по нему её можно найти в журнале. */
private class PlaybackProblem(@StringRes val message: Int, val code: String, val isSongUnavailable: Boolean)

/**
 * Играет текущую песню очереди; когда она закончилась или недоступна, выбирает следующую.
 * OK ставит песню на паузу, а при ошибке вызывает [onReport]; удержание OK вызывает [onFavoriteToggle].
 * Подсказка про пульт и название песни появляются в начале первых песен и на каждой паузе.
 * Очередь показывает кнопка меню, а на пультах без неё — удержание «Назад».
 */
@Composable
fun PlayerScreen(
    queue: SongQueue,
    channelsByUrl: Map<String, Channel>,
    isFavorite: Boolean,
    isKinescopeOn: Boolean,
    isQueueOpen: Boolean,
    onFavoriteToggle: () -> Unit,
    onQueueOpenChange: (Boolean) -> Unit,
    onSongSelected: (position: Int) -> Unit,
    onReport: (problem: String) -> Unit,
    onClose: () -> Unit,
) {
    val videoId = queue.current.videoId
    val songDescription = "$videoId «${queue.current.name}»"
    val playNextSong by rememberUpdatedState {
        if (queue.hasNext) onSongSelected(queue.position + 1)
    }
    val channelName = channelsByUrl[queue.current.channelUrl]?.name
    val position = if (queue.songs.size > 1) {
        stringResource(R.string.song_position, queue.position + 1, queue.songs.size)
    } else {
        null
    }
    val songDetails = listOfNotNull(channelName, position).joinToString(" · ").ifEmpty { null }
    val context = LocalContext.current
    var isTelevisionFormat by remember { mutableStateOf(false) }
    var hasBlackBars by remember { mutableStateOf(false) }
    val songPlayer = remember { SongPlayer(context, isKinescopeOn) { hasBlackBars = it } }
    val settings = remember { Settings(context) }
    var isLoading by remember { mutableStateOf(true) }
    var isPaused by remember { mutableStateOf(false) }
    var isStartHintShown by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    var semitones by remember { mutableIntStateOf(0) }
    var speedPercent by remember { mutableIntStateOf(ORIGINAL_SPEED_PERCENT) }
    var isShortPress by remember { mutableStateOf(false) }
    var isShortBackPress by remember { mutableStateOf(false) }
    var linkReloads by remember { mutableIntStateOf(0) }
    var problem by remember { mutableStateOf<PlaybackProblem?>(null) }
    var loadStartedAt by remember { mutableLongStateOf(0L) }

    fun changePitch(step: Int) {
        semitones = (semitones + step).coerceIn(PITCH_RANGE)
        songPlayer.tune(semitones, speedPercent)
    }

    fun changeSpeed(step: Int) {
        speedPercent = (speedPercent + step).coerceIn(SPEED_PERCENT_RANGE)
        songPlayer.tune(semitones, speedPercent)
    }

    fun handleCenterKey(event: KeyEvent) {
        when {
            event.type == KeyEventType.KeyUp -> {
                val shownProblem = problem
                when {
                    !isShortPress -> Unit
                    shownProblem != null -> onReport("${shownProblem.code}, video $videoId")
                    else -> songPlayer.togglePause()
                }
                isShortPress = false
            }
            event.nativeKeyEvent.repeatCount == 0 -> isShortPress = true
            isShortPress -> {
                isShortPress = false
                onFavoriteToggle()
            }
        }
    }

    fun handleBackKey(event: KeyEvent) {
        when {
            event.type == KeyEventType.KeyUp -> {
                if (isShortBackPress) {
                    if (isQueueOpen) onQueueOpenChange(false) else onClose()
                }
                isShortBackPress = false
            }
            event.nativeKeyEvent.repeatCount == 0 -> isShortBackPress = true
            isShortBackPress && !isQueueOpen -> {
                isShortBackPress = false
                onQueueOpenChange(true)
            }
        }
    }

    DisposableEffect(songPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) isLoading = false
                if (playbackState == Player.STATE_ENDED) playNextSong()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (!isPlaying || loadStartedAt == 0L) return
                Journal.event("player", "$songDescription: звук через ${System.currentTimeMillis() - loadStartedAt} мс")
                loadStartedAt = 0L
                if (settings.remoteHintCount < SONGS_WITH_HINT) {
                    settings.remoteHintCount++
                    isStartHintShown = true
                }
            }

            /** С включённым эффектом плеер не сообщает размер видео, поэтому он берётся из описания дорожки. */
            override fun onTracksChanged(tracks: Tracks) {
                val format = tracks.groups.find { it.type == C.TRACK_TYPE_VIDEO }?.getTrackFormat(0) ?: return
                isTelevisionFormat = format.width > 0 && format.width.toFloat() / format.height <= MAX_TELEVISION_RATIO
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                isPaused = !playWhenReady
            }

            override fun onPlayerError(error: PlaybackException) {
                val isLinkRejected = error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
                if (isLinkRejected && linkReloads < MAX_LINK_RELOADS) {
                    linkReloads++
                    Journal.event("player", "$songDescription: YouTube отклонил ссылку, беру новую ($linkReloads из $MAX_LINK_RELOADS)")
                } else {
                    Journal.problem("player", "$songDescription: не играет, ${error.errorCodeName}", error)
                    problem = playerProblem(error)
                }
            }
        }
        songPlayer.player.addListener(listener)
        onDispose {
            songPlayer.frameReport()?.let { Journal.event("player", "$songDescription: $it") }
            songPlayer.release()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        songPlayer.player.pause()
    }

    LaunchedEffect(isQueueOpen) {
        if (!isQueueOpen) focusRequester.requestFocus()
    }

    LaunchedEffect(videoId, linkReloads) {
        val startedAt = System.currentTimeMillis()
        if (linkReloads == 0) loadStartedAt = startedAt
        try {
            val streams = withContext(Dispatchers.IO) { SongStreamLoader().load(videoId) }
            Journal.event("player", "$songDescription: ссылки получены за ${System.currentTimeMillis() - startedAt} мс")
            songPlayer.play(streams, startPosition = songPlayer.player.currentPosition)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            Journal.problem("player", "$songDescription: не удалось получить ссылки", error)
            problem = loadingProblem(error)
        }
    }

    LaunchedEffect(isStartHintShown) {
        if (isStartHintShown) {
            delay(HINT_DISPLAY_MILLISECONDS)
            isStartHintShown = false
        }
    }

    LaunchedEffect(problem) {
        if (problem?.isSongUnavailable == true) {
            delay(ERROR_DISPLAY_MILLISECONDS)
            playNextSong()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onKeyEvent { event ->
                if (event.key == Key.Menu) {
                    val isPressed = event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0
                    if (isPressed) onQueueOpenChange(!isQueueOpen)
                    return@onKeyEvent true
                }
                if (event.key == Key.Back) {
                    handleBackKey(event)
                    return@onKeyEvent true
                }
                if (isQueueOpen && event.key in LIST_KEYS) return@onKeyEvent false
                if (event.key == Key.DirectionCenter || event.key == Key.Enter) {
                    handleCenterKey(event)
                    return@onKeyEvent true
                }
                val action: () -> Unit = when (event.key) {
                    Key.DirectionUp -> ({ changePitch(1) })
                    Key.DirectionDown -> ({ changePitch(-1) })
                    Key.DirectionLeft -> ({ changeSpeed(-SPEED_STEP_PERCENT) })
                    Key.DirectionRight -> ({ changeSpeed(SPEED_STEP_PERCENT) })
                    Key.MediaRewind -> songPlayer::seekBack
                    Key.MediaFastForward -> songPlayer::seekForward
                    Key.MediaPlayPause -> songPlayer::togglePause
                    else -> return@onKeyEvent false
                }
                if (event.type == KeyEventType.KeyDown) action()
                true
            }
            .focusRequester(focusRequester)
            .focusable(),
    ) {
        val television = when {
            !isKinescopeOn -> null
            isTelevisionFormat -> Television.CLASSIC
            hasBlackBars -> Television.WIDE
            else -> null
        }
        if (television != null) TelevisionBody(television)
        AndroidView(
            modifier = Modifier.fillMaxSize().padding(television?.screen ?: PaddingValues()),
            factory = {
                PlayerView(it).apply {
                    useController = false
                    isFocusable = false
                    keepScreenOn = true
                    player = songPlayer.player
                }
            },
        )
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().poolsideBackground(LocalKaraokeColors.current))
            if (problem == null) SongLoading(queue.current.name, songDetails)
        } else {
            ProgressLine(player = songPlayer.player, modifier = Modifier.align(Alignment.BottomCenter))
        }
        val isHintShown = (isPaused || isStartHintShown) && !isQueueOpen && !isLoading && problem == null
        val labelsTop = if (isHintShown) REMOTE_HINT_HEIGHT + LABELS_SPACING else SCREEN_TOP
        if (isHintShown) {
            RemoteHint(modifier = Modifier.align(Alignment.TopCenter))
            SongLabel(
                title = queue.current.name,
                details = songDetails,
                modifier = Modifier.align(Alignment.TopStart).padding(start = SCREEN_SIDE, top = labelsTop),
            )
        }
        if (!isQueueOpen && !isLoading) {
            TuningLabels(
                semitones = semitones,
                speedPercent = speedPercent,
                isFavorite = isFavorite,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = SCREEN_SIDE, top = labelsTop),
            )
        }
        problem?.let {
            ProblemCard(
                message = stringResource(it.message),
                code = it.code,
                isNextSongComing = it.isSongUnavailable && queue.hasNext,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        if (isQueueOpen) {
            QueuePanel(
                queue = queue,
                channelsByUrl = channelsByUrl,
                onSongSelected = { position ->
                    onQueueOpenChange(false)
                    if (position != queue.position) onSongSelected(position)
                },
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

private fun playerProblem(error: PlaybackException): PlaybackProblem = when (error.errorCode) {
    in NETWORK_ERRORS -> PlaybackProblem(R.string.problem_no_connection, error.errorCodeName, isSongUnavailable = false)
    PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ->
        PlaybackProblem(R.string.problem_link_rejected, error.errorCodeName, isSongUnavailable = true)
    else -> PlaybackProblem(R.string.problem_unknown, error.errorCodeName, isSongUnavailable = true)
}

/** Подходящего видео нет: [SongStreamLoader] сообщает об этом через [IllegalStateException]. */
private fun loadingProblem(error: Exception): PlaybackProblem {
    val code = error.javaClass.simpleName
    return when (error) {
        is ContentNotAvailableException -> PlaybackProblem(R.string.problem_video_closed, code, isSongUnavailable = true)
        is IOException -> PlaybackProblem(R.string.problem_no_connection, code, isSongUnavailable = false)
        is IllegalStateException -> PlaybackProblem(R.string.problem_no_format, code, isSongUnavailable = true)
        else -> PlaybackProblem(R.string.problem_unknown, code, isSongUnavailable = true)
    }
}
