package se.stadius.shared.repositories

import androidx.room.*
import se.stadius.shared.models.SpiritualSession

@Dao
interface SpiritualSessionDao {
    @Query("SELECT * FROM spiritual_sessions")
    fun getSpirits(type: String) : List<SpiritualSession>

    @Delete
    fun delete(spirit: SpiritualSession)


}