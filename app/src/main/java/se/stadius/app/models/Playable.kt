package se.stadius.app.models

open class Playable : Node() {
    var enclosure: Enclosure? = null
    var enclosures: MutableList<Enclosure> = mutableListOf()
    var isSaved : Boolean = false
    var number: Int = 0
    var position : Long = 0L
    var duration : Long = 0L
}
