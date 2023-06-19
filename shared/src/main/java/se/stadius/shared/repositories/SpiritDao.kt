package se.stadius.shared.repositories

import androidx.room.*
import se.stadius.shared.models.Favorite
import se.stadius.shared.models.Node
import se.stadius.shared.models.Spirit

@Dao
interface SpiritDao {
    @Query("SELECT * FROM spirits")
    fun getSpirits(type: String) : List<Spirit>

    @Delete
    fun delete(spirit: Spirit)


}