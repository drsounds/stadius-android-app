package se.stadius.app.repositories

import androidx.room.*
import se.stadius.app.models.Favorite
import se.stadius.app.models.Entity

@Dao
interface NodeDao {
    @Query("SELECT * FROM nodes WHERE type = :type")
    fun getNodesByType(type: String) : List<Entity>

    @Delete
    fun delete(node: Entity)

    @Query("SELECT * FROM nodes WHERE uri = :uri")
    fun getNodeByUri(uri: String) : Entity?

    @Update
    fun updateNodes(vararg nodes: Entity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(vararg nodes: Entity)

}