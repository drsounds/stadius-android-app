package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import se.stadius.app.utils.colorFromHTML
import java.text.SimpleDateFormat
import java.util.*

open class Episode : Node() {
    var enclosures: MutableList<Enclosure> = mutableListOf()
    var segments : MutableList<Segment> = mutableListOf()
    var persons : MutableList<Person> = mutableListOf()
    var isSaved : Boolean = false
    var transcript : Transcript? = null
    var published : Date? = null
    var season: Season? = null
}