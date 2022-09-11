package se.stadius.app.models


class Season : Entity() {
    var number: Int = 0
    var show: Show? = null
    var isExpanded: Boolean = true
    var episodes: MutableList<Episode> = mutableListOf()
}