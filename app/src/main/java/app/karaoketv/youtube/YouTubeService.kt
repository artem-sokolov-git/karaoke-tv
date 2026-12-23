/** Доступ к YouTube через NewPipeExtractor. */
package app.karaoketv.youtube

import okhttp3.OkHttpClient
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.StreamingService
import org.schabi.newpipe.extractor.localization.Localization

/** Русский язык нужен, чтобы YouTube не переводил названия песен. */
val youTubeService: StreamingService by lazy {
    NewPipe.init(HttpDownloader(OkHttpClient()), Localization("ru", "RU"))
    ServiceList.YouTube
}
