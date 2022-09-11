package se.stadius.app.repositories

import androidx.room.*
import se.stadius.app.models.Favorite
import se.stadius.app.models.Entity
import se.stadius.app.models.Spirit

@Dao
interface SpiritDao {
    @Query("SELECT * FROM spirits")
    fun getSpirits(type: String) : List<Spirit>

    @Delete
    fun delete(spirit: Spirit)


}