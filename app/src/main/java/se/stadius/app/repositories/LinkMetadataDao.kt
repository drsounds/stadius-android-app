package se.stadius.app.repositories

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import se.stadius.app.models.LinkMetadataCache

@Dao
interface LinkMetadataDao {
    @Query("SELECT * FROM link_metadata_cache WHERE url = :url")
    suspend fun get(url: String): LinkMetadataCache?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(entry: LinkMetadataCache)
}
