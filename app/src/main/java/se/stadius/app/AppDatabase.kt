package se.stadius.app

import androidx.room.Database
import androidx.room.RoomDatabase
import se.stadius.app.models.SavedObject
import se.stadius.app.repositories.SavedObjectDao

@Database(entities = [SavedObject::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): SavedObjectDao
}