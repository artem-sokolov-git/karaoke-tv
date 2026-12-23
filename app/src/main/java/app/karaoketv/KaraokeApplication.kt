/** Приложение: начинает журнал и хранит единственный каталог песен. */
package app.karaoketv

import android.app.Application
import app.karaoketv.diagnostics.Journal
import app.karaoketv.storage.SongCatalog
import app.karaoketv.storage.SongDatabase

class KaraokeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Journal.start(this, "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
    }

    val catalog by lazy {
        val database = SongDatabase.open(this)
        SongCatalog(database.songs(), database.channels())
    }
}
