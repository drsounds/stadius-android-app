package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import se.stadius.app.utils.colorFromHTML
import java.text.SimpleDateFormat
import java.util.*

open class Episode : Playable() {
    var segments : MutableList<Segment> = mutableListOf()
    var persons : MutableList<Person> = mutableListOf()
    var transcript : Transcript? = null
    var season: Season? = null
}