package se.stadius.app.models

class Storylet : Playable() {
    var sponsor : Sponsor? = null
    var objects: MutableList<SegmentObject> = mutableListOf()
}