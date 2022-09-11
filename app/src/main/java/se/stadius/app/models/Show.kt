package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import se.stadius.app.utils.colorFromHTML
import java.util.*


class Show : Entity() {
    var publisher : Publisher? = null // URL to
    var isSaved: Boolean = false
    var isFollowing : Boolean = false
    var memberships : MutableList<Membership> = mutableListOf()
    var episodes : MutableList<Episode> = mutableListOf()
    var seasons : MutableList<Season> = mutableListOf()
    var persons: MutableList<Person> = mutableListOf()
    var tags: MutableList<Tag> = mutableListOf() 
}
