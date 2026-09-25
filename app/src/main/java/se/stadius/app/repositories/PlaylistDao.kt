package se.stadius.app.repositories

import androidx.room.*
import se.stadius.app.models.PlaylistRecord
import se.stadius.app.models.PlaylistRowEntry

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    suspend fun getAll(): List<PlaylistRecord>

    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun getById(id: String): PlaylistRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: PlaylistRecord)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM playlist_rows WHERE playlistId = :playlistId ORDER BY position ASC")
    suspend fun getRows(playlistId: String): List<PlaylistRowEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRow(row: PlaylistRowEntry): Long

    @Query("DELETE FROM playlist_rows WHERE playlistId = :playlistId")
    suspend fun deleteRows(playlistId: String)
}
