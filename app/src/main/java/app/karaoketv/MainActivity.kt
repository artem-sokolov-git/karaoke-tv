/** Точка входа: обновляет каталог песен и показывает приложение. */
package app.karaoketv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.karaoketv.ui.KaraokeApp
import app.karaoketv.ui.KaraokeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val catalog = (application as KaraokeApplication).catalog
        catalog.refresh()
        setContent {
            KaraokeTheme {
                KaraokeApp(catalog)
            }
        }
    }
}
