package se.stadius.app.models

import java.util.*

open class CreativeNode : Node() {
    var isSaved: Boolean = false
    var publisher : Publisher? = null // URL to
    var released: Date? = null
    var creators: MutableList<Creator> = mutableListOf()
}