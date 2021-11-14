package se.stadius.app.models

import androidx.compose.ui.graphics.ImageBitmap
import java.text.SimpleDateFormat
import java.util.*

data class Episode(
    val id: String?,
    val number: Int,
    val name: String?,
    val description: String?,
    val imageUrl: String?,
    val color: String?,
    val season: Season?,
    val url : String?,
    val published : Date?,
    val image: ImageBitmap?,
    var sponsor : Sponsor?,
    var eligibility: Eligibility?,
    var location: Location?,
    val uri : String?,
    var position : Long = 0,
    var duration : Long = 0

) {
    fun toSavedObject() : SavedObject {
        return SavedObject(
            name=this.name!!,
            description = this.description!!,
            imageUrl = this.imageUrl!!,
            uri = this.uri!!,
            pubDate = this.published!!,
            added = Date(),
            type = "episode"
        )
    }
    val enclosures: MutableList<Enclosure> = mutableListOf()
}