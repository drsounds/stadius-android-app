package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import se.stadius.app.utils.colorFromHTML
import java.util.*


data class Show (
    var id: String?,
    var name: String?,
    var description : String?,
    var imageUrl : String?,
    var url : String?,
    var colorHex : String?,
    var image: ImageBitmap?,
    var membershipUrl : String?,
    var tokenUrl : String?,
    var publisher : Publisher?, // URL to
    var privacyPolicyUrl: String?, // URL to privacy policy page
    var termsOfUseUrl: String?, // URL to the publisher's terms of use
    var uri : String?,
    var received : Date = Date(),
    var isFollowing: Boolean = false
) {
    var isSaved: Boolean = false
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
        return node
    }
    val color : Color
        get() : Color {
        return colorFromHTML(colorHex)
    }
}
