package se.stadius.app.models

class Storylet : Node() {
    var sponsor : Sponsor? = null
    var segments: MutableList<StoryletSegment> = mutableListOf()
}