package se.stadius.shared.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import se.stadius.shared.utils.colorFromHTML
import java.util.*


class Show : CreativeSeries<Season>() {
    var isFollowing : Boolean = false
    var rssFeedUrl: String? = null
    var memberships : MutableList<Membership> = mutableListOf()
    var seasons: MutableList<Season>
        get() {
            return contents
        }
        set(value) {
            contents = value
        }
    var episodes: MutableList<Episode> = mutableListOf()
    var persons: MutableList<Person> = mutableListOf()
    var tags: MutableList<Tag> = mutableListOf()
}
