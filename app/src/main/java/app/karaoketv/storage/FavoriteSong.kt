/** Отметка об избранной песне. */
package app.karaoketv.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_songs")
data class FavoriteSong(
    @PrimaryKey val videoId: String,
    val addedAt: Long,
)
