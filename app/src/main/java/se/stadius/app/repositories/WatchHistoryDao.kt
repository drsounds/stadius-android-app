package se.stadius.app.repositories

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import se.stadius.app.models.WatchHistoryEntry

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history ORDER BY updated_at DESC")
    fun observeAll(): Flow<List<WatchHistoryEntry>>

    @Query("SELECT * FROM watch_history WHERE uri = :uri")
    fun observeByUri(uri: String): Flow<WatchHistoryEntry?>

    @Query("SELECT * FROM watch_history WHERE uri = :uri")
    suspend fun getByUri(uri: String): WatchHistoryEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WatchHistoryEntry)

    @Query("DELETE FROM watch_history WHERE uri = :uri")
    suspend fun deleteByUri(uri: String)

    @Query("DELETE FROM watch_history")
    suspend fun clear()
}
