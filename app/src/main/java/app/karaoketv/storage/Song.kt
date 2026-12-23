/** Песня из канала. */
package app.karaoketv.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey val videoId: String,
    val name: String,
    val channelUrl: String,
) {
    val pictureUrl: String get() = "https://i.ytimg.com/vi/$videoId/mqdefault.jpg"
}
