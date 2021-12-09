package se.stadius.app

import androidx.room.Database
import androidx.room.RoomDatabase
import se.stadius.app.models.Favorite
import se.stadius.app.models.Node
import se.stadius.app.repositories.FavoriteDao
import se.stadius.app.repositories.NodeDao

@Database(entities = [Node::class, Favorite::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favorites(): FavoriteDao
    abstract fun nodes(): NodeDao
}