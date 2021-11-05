package se.stadius.app.models

data class Episode(
    val id: String?,
    val number: Int,
    val name: String?,
    val description: String?,
    val imageUrl: String?,
    val color: String,
    val season: Season?,
    val url : String?
) {
    val enclosures: MutableList<Enclosure> = mutableListOf()
}