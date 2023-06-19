package se.stadius.shared.models

class Creator : Node() {
    var shows : MutableList<Show> = mutableListOf()
    var episodes: MutableList<Episode> = mutableListOf()
    fun toCreator() :Creator {
        var node = Creator()
        node.name = name
        node.description = description
        node.colorHex = colorHex
        node.type = type
        node.id = id
        node.slug = slug
        node.uri = uri
        return node
    }
}
