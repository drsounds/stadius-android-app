package se.stadius.app.models

data class Season(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String?,
    val number: Int,
    val show: Show,
    val url : String?,
    var color : String?
) {
    val episodes: MutableList<Episode> = mutableListOf()
}