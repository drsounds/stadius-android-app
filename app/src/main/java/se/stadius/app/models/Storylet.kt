package se.stadius.app.models

data class Storylet(
    val name : String?,
    val description : String?,
    var sponsor : Sponsor?
) {
    val segments: MutableList<StoryletSegment> = mutableListOf()
}