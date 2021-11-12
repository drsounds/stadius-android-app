package se.stadius.app.models

import androidx.compose.ui.graphics.ImageBitmap
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.text.SimpleDateFormat
import java.util.*

data class Episode(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String?,
    @ColumnInfo(name = "number")
    val number: Int,
    @ColumnInfo(name = "name")
    val name: String?,
    @ColumnInfo(name = "description")
    val description: String?,
    @ColumnInfo(name = "imageUrl")
    val imageUrl: String?,
    @ColumnInfo(name = "color")
    val color: String?,
    val season: Season?,
    @ColumnInfo(name = "url")
    val url : String?,
    val published : Date?,
    val image: ImageBitmap?,
    @Relation(
        parentColumn = "sponsorId",
        entityColumn = "episodeId"
    )
    var sponsor : Sponsor?,
    @Relation(
        parentColumn = "uuid",
        entityColumn = "episodeId"
    )
    var eligibility: Eligibility?,
    @Relation(
        parentColumn = "locationId",
        entityColumn = "episodeId"
    )
    var location: Location?,
    @ColumnInfo(name = "url")
    val uri : String?

) {
    val soundbites: MutableList<Soundbite> = mutableListOf()
    @Relation(
        parentColumn = "uuid",
        entityColumn = "episodeId"
    )
    val enclosures: MutableList<Enclosure> = mutableListOf()
    val creators: MutableList<Creator> = mutableListOf()
    val persons: MutableList<Person> = mutableListOf()
}