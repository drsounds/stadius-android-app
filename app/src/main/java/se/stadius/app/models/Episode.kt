package se.stadius.app.models

data class Episode(
    val id: String,
    val number: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val color: String,
    val season: Season,
) {
    val enclosures: List<Enclosure> = ArrayList()
}