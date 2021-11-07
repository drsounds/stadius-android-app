package se.stadius.app.models

import androidx.compose.ui.graphics.ImageBitmap


data class Show (
    val name: String?,
    val description : String?,
    val imageUrl : String?,
    val url : String?,
    var color : String?,
    val image: ImageBitmap?
) {
    val episodes : MutableList<Episode> = mutableListOf()
    val seasons : MutableList<Season> = mutableListOf()
}
