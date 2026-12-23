/** База каналов и песен на устройстве. */
package app.karaoketv.storage

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SongDao {
    @Query("SELECT * FROM songs")
    abstract fun observeAll(): Flow<List<Song>>

    @Query(
        "SELECT songs.* FROM songs JOIN recent_songs ON recent_songs.videoId = songs.videoId " +
            "ORDER BY playedAt DESC LIMIT :limit",
    )
    abstract fun observeRecent(limit: Int): Flow<List<Song>>

    @Query(
        "SELECT songs.* FROM songs JOIN favorite_songs ON favorite_songs.videoId = songs.videoId " +
            "ORDER BY addedAt DESC",
    )
    abstract fun observeFavorites(): Flow<List<Song>>

    @Query("SELECT COUNT(*) FROM songs WHERE videoId IN (:videoIds)")
    abstract suspend fun countSaved(videoIds: List<String>): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun save(songs: List<Song>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun addIfMissing(song: Song)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun saveRecent(recentSong: RecentSong)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun addFavorite(favoriteSong: FavoriteSong)

    @Query("DELETE FROM favorite_songs WHERE videoId = :videoId")
    abstract suspend fun removeFavorite(videoId: String)
}

@Dao
abstract class ChannelDao {
    @Query(
        "SELECT channels.*, (SELECT COUNT(*) FROM songs WHERE channelUrl = url) AS songCount " +
            "FROM channels ORDER BY name",
    )
    abstract fun observeAll(): Flow<List<ChannelWithSongCount>>

    @Query("SELECT * FROM channels")
    abstract suspend fun all(): List<Channel>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun add(channel: Channel)

    @Query("UPDATE channels SET avatarUrl = :avatarUrl WHERE url = :url")
    abstract suspend fun saveAvatar(url: String, avatarUrl: String)

    @Query("UPDATE channels SET isFullyLoaded = 1 WHERE url = :url")
    abstract suspend fun markFullyLoaded(url: String)

    @Query("DELETE FROM channels WHERE url = :url")
    protected abstract suspend fun deleteChannel(url: String)

    @Query("DELETE FROM songs WHERE channelUrl = :url")
    protected abstract suspend fun deleteSongs(url: String)

    @Transaction
    open suspend fun remove(url: String) {
        deleteSongs(url)
        deleteChannel(url)
    }
}

/** Правило отбора песен изменилось, поэтому каналы нужно просмотреть заново. */
private val RELOAD_CHANNELS = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("UPDATE channels SET isFullyLoaded = 0")
    }
}

private val ADD_AVATARS = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE channels ADD COLUMN avatarUrl TEXT")
    }
}

private val ADD_FAVORITES = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE favorite_songs (videoId TEXT NOT NULL, addedAt INTEGER NOT NULL, PRIMARY KEY(videoId))",
        )
    }
}

@Database(
    entities = [Song::class, RecentSong::class, FavoriteSong::class, Channel::class],
    version = 6,
    exportSchema = false,
)
abstract class SongDatabase : RoomDatabase() {
    abstract fun songs(): SongDao

    abstract fun channels(): ChannelDao

    companion object {
        fun open(context: Context): SongDatabase =
            Room.databaseBuilder(context, SongDatabase::class.java, "songs.db")
                .addMigrations(RELOAD_CHANNELS, ADD_AVATARS, ADD_FAVORITES)
                // Версии 1 и 2 были только у первых пробных установок.
                .fallbackToDestructiveMigrationFrom(dropAllTables = true, 1, 2)
                .build()
    }
}
