/** Канал, добавленный пользователем. */
package app.karaoketv.storage

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** [isFullyLoaded] — все видео канала просмотрены, дальше достаточно искать новые. */
@Entity(tableName = "channels")
data class Channel(
    @PrimaryKey val url: String,
    val name: String,
    val isFullyLoaded: Boolean = false,
    val avatarUrl: String? = null,
)

data class ChannelWithSongCount(
    @Embedded val channel: Channel,
    val songCount: Int,
)
