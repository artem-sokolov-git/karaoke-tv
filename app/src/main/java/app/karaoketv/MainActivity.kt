/** Точка входа: обновляет каталог песен и показывает приложение. */
package app.karaoketv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import app.karaoketv.storage.Settings
import app.karaoketv.ui.KaraokeApp
import app.karaoketv.ui.KaraokeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val catalog = (application as KaraokeApplication).catalog
        catalog.refresh()
        val settings = Settings(this)
        setContent {
            var theme by remember { mutableStateOf(settings.colorTheme) }
            KaraokeTheme(theme) {
                KaraokeApp(
                    catalog = catalog,
                    theme = theme,
                    onThemeChange = {
                        theme = it
                        settings.colorTheme = it
                    },
                )
            }
        }
    }
}
