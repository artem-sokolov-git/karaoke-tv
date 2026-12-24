/** Настройки приложения на устройстве. */
package app.karaoketv.storage

import android.content.Context
import androidx.core.content.edit

private const val GUIDE_SEEN = "isGuideSeen"

class Settings(context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var isGuideSeen: Boolean
        get() = preferences.getBoolean(GUIDE_SEEN, false)
        set(value) = preferences.edit { putBoolean(GUIDE_SEEN, value) }
}
