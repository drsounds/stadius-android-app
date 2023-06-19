package se.stadius.shared.models

open class PlayableCreativeNode : ConsumableCreativeNode() {
    var number: Int = 0
    var position : Long = 0L
    var duration : Long = 0L
    val isPlayable : Boolean
        get() {
            return (enclosure?.url != null)
        }
    fun toPlayable() : PlayableCreativeNode {
        var playable = PlayableCreativeNode()
        playable.name = name
        playable.imageUrl = imageUrl
        playable.duration = duration
        playable.number = number
        playable.type = type
        playable.isFavorite = isFavorite
        playable.position = position
        playable.published = published
        playable.colorHex = colorHex
        playable.enclosure = enclosure
        if (playable.belongsToContext != null) {
            playable.belongsToContext = belongsToContext!!.toNode()
        }
        if (playable.belongsTo != null) {
            playable.belongsTo = belongsTo!!.toNode()
        }
        playable.uri = uri
        playable.type = type
        playable.id = id
        playable.slug = slug
        return playable
    }
}
