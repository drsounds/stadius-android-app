package se.stadius.app

import androidx.room.Database
import androidx.room.RoomDatabase
import se.stadius.app.models.Favorite
import se.stadius.app.repositories.FavoriteDao

@Database(entities = [Favorite::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favorites(): FavoriteDao
}