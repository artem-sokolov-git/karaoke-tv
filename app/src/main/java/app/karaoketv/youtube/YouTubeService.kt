/** Доступ к YouTube через NewPipeExtractor. */
package app.karaoketv.youtube

import okhttp3.OkHttpClient
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.StreamingService
import org.schabi.newpipe.extractor.localization.Localization

/** Общий сетевой клиент: если IPv6 не отвечает, он сразу пробует IPv4, а не ждёт восемь секунд. */
val youTubeClient = OkHttpClient()

/** Русский язык нужен, чтобы YouTube не переводил названия песен. */
val youTubeService: StreamingService by lazy {
    NewPipe.init(HttpDownloader(youTubeClient), Localization("ru", "RU"))
    ServiceList.YouTube
}
