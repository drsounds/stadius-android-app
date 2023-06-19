package se.stadius.shared.models

open class ConsumableCreativeNode : CreativeNode() {
    var enclosure: Enclosure? = null
    var enclosures: MutableList<Enclosure> = mutableListOf()
    var segments : MutableList<Segment> = mutableListOf()
}