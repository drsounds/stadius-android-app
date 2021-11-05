package se.stadius.app.models

data class StoryletSegment(
    val name : String,
    val description: String,
) {
    val objects: MutableList<StoryletObject> = mutableListOf()
}