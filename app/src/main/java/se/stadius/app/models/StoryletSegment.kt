package se.stadius.app.models

data class StoryletSegment(
    val name : String,
    val description: String,
) {
    val objects: List<StoryletObject> = ArrayList()
}