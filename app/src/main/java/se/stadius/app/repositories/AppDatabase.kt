package se.stadius.app.repositories

import androidx.room.Database
import androidx.room.RoomDatabase
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show

@Database(
    entities = [Show::class, Season::class, Episode::class, Enclosure::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun showDAO(): ShowDAO
}