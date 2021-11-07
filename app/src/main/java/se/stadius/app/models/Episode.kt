package se.stadius.app.models

import androidx.compose.ui.graphics.ImageBitmap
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
    val image: ImageBitmap?
) {
    val enclosures: MutableList<Enclosure> = mutableListOf()
}