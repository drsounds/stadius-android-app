package se.stadius.shared.models

class Storylet : PlayableCreativeNode() {
    var sponsor : Sponsor? = null
    var objects: MutableList<SegmentObject> = mutableListOf()
}