package se.stadius.app

import androidx.room.Database
import androidx.room.RoomDatabase
import se.stadius.app.models.Favorite
import se.stadius.app.models.Node
import se.stadius.app.models.Spirit
import se.stadius.app.models.SpiritualSession
import se.stadius.app.repositories.FavoriteDao
import se.stadius.app.repositories.NodeDao
import se.stadius.app.repositories.SpiritDao
import se.stadius.app.repositories.SpiritualSessionDao

@Database(entities = [Node::class, Spirit::class, SpiritualSession::class, Favorite::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favorites(): FavoriteDao
    abstract fun nodes(): NodeDao
    abstract fun spirits(): SpiritDao
    abstract fun spiritualSessions(): SpiritualSessionDao
}