package se.stadius.shared.models

open class Episode : PlayableCreativeNode() {
    var persons : MutableList<Person> = mutableListOf()
    var transcript : Transcript? = null
    var season: Season?
        get() {
            return belongsToContext as Season?
        }
        set(value) {
            belongsToContext = value
        }
    var show: Show?
        get() {
            return belongsTo as Show?
        }
        set(value) {
            belongsTo = value
        }
    override var isVideo: Boolean
        get() {
            return if (show != null && show!!.isVideo) {
                show!!.isVideo
            } else if (season != null && season!!.show != null && season!!.show != null) {
                season!!.show!!.isVideo
            } else {
                super.isVideo
            }
        }
        set(value) {
            super.isVideo = value
        }
    fun toEpisode() : Episode {
        var node = Episode()
        node.name = name
        node.description = description
        node.colorHex = colorHex
        node.type = type
        node.id = id
        node.slug = slug
        node.uri = uri
        node.number = number
        return node
    }
}