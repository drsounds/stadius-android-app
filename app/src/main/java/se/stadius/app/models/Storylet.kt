package se.stadius.app.models

data class Storylet(
    val name : String?,
    val description : String?
) {
    val segments: MutableList<StoryletSegment> = mutableListOf()
}