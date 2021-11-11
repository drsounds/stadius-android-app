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
    val uri : String?

) {
    val soundbites: MutableList<Soundbite> = mutableListOf()
    val enclosures: MutableList<Enclosure> = mutableListOf()
    val creators: MutableList<Creator> = mutableListOf()
    val persons: MutableList<Person> = mutableListOf()
}