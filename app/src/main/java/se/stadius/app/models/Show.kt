package se.stadius.app.models

import androidx.compose.ui.graphics.ImageBitmap
import se.stadius.app.db
import java.util.*


data class Show (
    val name: String?,
    val description : String?,
    val imageUrl : String?,
    val url : String?,
    var color : String?,
    val image: ImageBitmap?,
    val membershipUrl : String?,
    val tokenUrl : String?,
    val publisher : Publisher?, // URL to
    val privacyPolicyUrl: String?, // URL to privacy policy page
    val termsOfUseUrl: String?, // URL to the publisher's terms of use
    val uri : String?,
    val received : Date = Date()
) {
    val memberships : MutableList<Membership> = mutableListOf()
    val episodes : MutableList<Episode> = mutableListOf()
    val seasons : MutableList<Season> = mutableListOf()
    val persons: MutableList<Person> = mutableListOf()
    val tags: MutableList<Tag> = mutableListOf()
    fun saveToLibrary() : Node {
        val node = Node(
            name=this.name!!,
            description =this.description!!,
            type="episode",
            uri=this.uri!!,
            duration = 0,
            parentId = "",
            seasonId = "",
            showId = this.uri,
            imageUrl = this.imageUrl!!,
            position = 0,
            number = 0,
            episodeId = this.uri
        )
        if (db != null) {
            db!!.nodes().insertAll(
                node
            )
        }
        return node
    }
}
