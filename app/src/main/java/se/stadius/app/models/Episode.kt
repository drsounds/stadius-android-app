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
    @Relation(
        parentColumn = "uuid",
        entityColumn = "seasonId"
    )
    val season: Season?,
    @ColumnInfo(name = "url")
    val url : String?,
    val image: ImageBitmap?,
    @Relation(
        parentColumn = "id",
        entityColumn = "sponsorId"
    )
    var sponsor : Sponsor?,
    @Relation(
        parentColumn = "uuid",
        entityColumn = "eligiblityId"
    )
    var eligibility: Eligibility?,
    @Relation(
        parentColumn = "uuid",
        entityColumn = "locationId"
    )
    var location: Location?,
    @ColumnInfo(name = "url")
    val uri : String?,
    @ColumnInfo(name="pubDate")
    val published : Date?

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