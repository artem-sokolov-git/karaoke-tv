/** Настройки приложения на устройстве. */
package app.karaoketv.storage

import android.content.Context
import androidx.core.content.edit

private const val REMOTE_HINT_COUNT = "remoteHintCount"
private const val COLOR_THEME = "colorTheme"
private const val VIDEO_EFFECT = "videoEffect"

enum class ColorTheme { EVENING, DAY }

enum class VideoEffect { NONE, KINESCOPE, NEON }

class Settings(context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Сколько раз подсказка про пульт сама появлялась в начале песни. */
    var remoteHintCount: Int
        get() = preferences.getInt(REMOTE_HINT_COUNT, 0)
        set(value) = preferences.edit { putInt(REMOTE_HINT_COUNT, value) }

    var colorTheme: ColorTheme
        get() = ColorTheme.entries.find { it.name == preferences.getString(COLOR_THEME, null) } ?: ColorTheme.EVENING
        set(value) = preferences.edit { putString(COLOR_THEME, value.name) }

    var videoEffect: VideoEffect
        get() = VideoEffect.entries.find { it.name == preferences.getString(VIDEO_EFFECT, null) } ?: VideoEffect.NONE
        set(value) = preferences.edit { putString(VIDEO_EFFECT, value.name) }
}
