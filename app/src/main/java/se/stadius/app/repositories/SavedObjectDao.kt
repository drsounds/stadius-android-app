package se.stadius.app.repositories

import androidx.room.*
import se.stadius.app.models.SavedObject

@Dao
interface SavedObjectDao {
    @Query("SELECT * FROM savedObjects")
    fun loadAllSavedObjects() : List<SavedObject>
    @Query("SELECT * FROM savedObjects WHERE type = :type")
    fun loadAllSavedObjectsByType(type: String) : List<SavedObject>

    @Delete
    fun delete(savedObject: SavedObject)

    @Query("SELECT * FROM savedObjects WHERE uri = :uri")
    fun getSavedObjectByUri(uri: String) : SavedObject?

    @Update
    fun updateSavedObjects(vararg savedObjects: SavedObject)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(vararg savedObjects: SavedObject)

}