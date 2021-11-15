package se.stadius.app.models

import androidx.compose.ui.graphics.ImageBitmap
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
    val received : Date = Date(),
) {
    fun toSavedObject() : SavedObject {
        return SavedObject(
            name=this.name!!,
            description = this.description!!,
            imageUrl = this.imageUrl!!,
            added = Date(),
            pubDate = Date(),
            uri = this.uri!!,
            number = 0,
            isPlayLater = false,
            isFavorite = false,
            parentId = "",
            position = 0,
            duration = 0,
            type = "show",
            contentUrl = this.url!!
        )
    }
    val memberships : MutableList<Membership> = mutableListOf()
    val episodes : MutableList<Episode> = mutableListOf()
    val seasons : MutableList<Season> = mutableListOf()
    val persons: MutableList<Person> = mutableListOf()
}
