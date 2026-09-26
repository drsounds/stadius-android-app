package se.stadius.app

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import se.stadius.app.models.LinkMetadataCache
import se.stadius.app.models.PlaylistRecord
import se.stadius.app.models.PlaylistRowEntry
import se.stadius.app.models.WatchHistoryEntry
import se.stadius.app.repositories.LinkMetadataDao
import se.stadius.app.repositories.PlaylistDao
import se.stadius.app.repositories.WatchHistoryDao

@Database(
    entities = [WatchHistoryEntry::class, PlaylistRecord::class, PlaylistRowEntry::class, LinkMetadataCache::class],
    version = 4
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun linkMetadataDao(): LinkMetadataDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "stadius.db"
                )
                    // No migrations exist yet; every entity here is a
                    // resumable cache or an on-device fallback (the primary
                    // playlist store is Firestore, see
                    // FirestorePlaylistStadiusService), so wiping it on
                    // upgrade is an acceptable cost.
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
