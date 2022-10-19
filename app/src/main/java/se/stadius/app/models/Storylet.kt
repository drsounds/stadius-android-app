package se.stadius.app.models

class Storylet : PlayableCreativeNode() {
    var sponsor : Sponsor? = null
    var objects: MutableList<SegmentObject> = mutableListOf()
}