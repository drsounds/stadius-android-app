package se.stadius.app.repositories

import androidx.room.*
import se.stadius.app.models.Favorite
import se.stadius.app.models.Node

@Dao
interface NodeDao {
    @Query("SELECT * FROM nodes WHERE type = :type")
    fun getNodesByType(type: String) : List<Node>

    @Delete
    fun delete(node: Node)

    @Query("SELECT * FROM nodes WHERE uri = :uri")
    fun getNodeByUri(uri: String) : Node?

    @Update
    fun updateNodes(vararg nodes: Node)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(vararg nodes: Node)

}