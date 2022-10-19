package se.stadius.app.models

open class ConsumableCreativeNode : CreativeNode() {
    var enclosure: Enclosure? = null
    var enclosures: MutableList<Enclosure> = mutableListOf()
    var segments : MutableList<ConsumableCreativeSegment> = mutableListOf()
}