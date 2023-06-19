package se.stadius.shared.repositories

import androidx.room.*
import se.stadius.shared.models.Favorite

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites")
    fun loadAllFavorites() : List<Favorite>

    @Delete
    fun delete(favorite: Favorite)

    @Query("SELECT * FROM favorites WHERE uri = :uri")
    fun getFavoriteByUri(uri: String) : Favorite?

    @Update
    fun updateFavorites(vararg favorites: Favorite)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(vararg favorites: Favorite)
    
}