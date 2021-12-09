package se.stadius.app.models

import androidx.compose.ui.graphics.ImageBitmap
import se.stadius.app.db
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
    
    val enclosures: MutableList<Enclosure> = mutableListOf()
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
            seasonId = this.season.uri!!,
            showId = this.season.show.uri!!,
            imageUrl = this.imageUrl!!,
            position = 0,
            number = this.number,
            episodeId = this.uri
        )
        if (db != null) {
            db!!.nodes().insertAll(
                node
            )
            this.season.saveToLibrary()
        }
        return node
    }
}