package se.stadius.app.repositories

import androidx.room.Dao
import androidx.room.Query
import se.stadius.app.models.Episode
import se.stadius.app.models.Show

@Dao
interface ShowDAO {
    @Query("SELECT * FROM `show` WHERE id = (:id)")
    fun getShowById(id: String): Show?

    @Query("SELECT * FROM `episode` WHERE guid = (:id)")
    fun getEpisodeById(guid: String): Episode?

}