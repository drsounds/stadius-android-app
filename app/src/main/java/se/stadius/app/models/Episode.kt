package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import se.stadius.app.utils.colorFromHTML
import java.text.SimpleDateFormat
import java.util.*

data class Episode(
    var id: String?,
    var number: Int,
    var name: String?,
    var description: String?,
    var imageUrl: String?,
    var colorHex: String?,
    var season: Season?,
    var url : String?,
    var published : Date?,
    var image: ImageBitmap?,
    var sponsor : Sponsor?,
    var eligibility: Eligibility?,
    var location: Location?,
    var uri : String?,
    var position : Long = 0,
    var duration : Long = 0,
    var isFavorite: Boolean = false

) {
    var enclosures: MutableList<Enclosure> = mutableListOf()
    val segments : MutableList<Segment> = mutableListOf()
    val persons : MutableList<Person> = mutableListOf()
    var isSaved : Boolean = false
    var transcript : Transcript? = null
    fun removeFromLibrary() {

    }
    fun saveToLibrary() : Node {
        val node = Node(
            name=this.name!!,
            description =this.description!!,
            type="episode",
            uri=this.uri!!,
            duration = this.duration,
            parentId = this.season!!.uri!!,
            seasonId = this.season!!.uri!!,
            showId = this.season!!.show.uri!!,
            imageUrl = this.imageUrl!!,
            position = 0,
            number = this.number,
            episodeId = this.uri
        )
        return node
    }
    val color : Color
        get() : Color {
        return colorFromHTML(colorHex)
    }
}