package se.stadius.shared.repositories

import androidx.room.*
import retrofit2.http.Query
import se.stadius.shared.models.Favorite
import se.stadius.shared.models.Node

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