/** Настройки приложения на устройстве. */
package app.karaoketv.storage

import android.content.Context
import androidx.core.content.edit

private const val REMOTE_HINT_COUNT = "remoteHintCount"

class Settings(context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Сколько раз подсказка про пульт сама появлялась в начале песни. */
    var remoteHintCount: Int
        get() = preferences.getInt(REMOTE_HINT_COUNT, 0)
        set(value) = preferences.edit { putInt(REMOTE_HINT_COUNT, value) }
}
