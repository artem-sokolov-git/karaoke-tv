/** Отметка о последнем запуске песни. */
package app.karaoketv.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_songs")
data class RecentSong(
    @PrimaryKey val videoId: String,
    val playedAt: Long,
)
