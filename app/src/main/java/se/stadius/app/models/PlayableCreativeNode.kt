package se.stadius.app.models

open class PlayableCreativeNode : ConsumableCreativeNode() {
    var number: Int = 0
    var position : Long = 0L
    var duration : Long = 0L

    /**
     * A publish window (Space Play's Spacify episodes and videos): "upcoming"
     * before [availableFrom], "expired" after [availableUntil], else
     * "available"; null when the service has none.
     */
    var availability : String? = null
    var availableFrom : java.util.Date? = null
    var availableUntil : java.util.Date? = null
    val isUpcoming : Boolean get() = availability == "upcoming"
    val isExpired : Boolean get() = availability == "expired"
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
        playable.availability = availability
        playable.availableFrom = availableFrom
        playable.availableUntil = availableUntil
        if (belongsToContext != null) {
            playable.belongsToContext = belongsToContext!!.toNode()
        }
        // The show, kept so a restored player still names it.
        if (belongsTo != null) {
            playable.belongsTo = belongsTo!!.toNode()
        }
        playable.uri = uri
        playable.url = url
        playable.type = type
        playable.id = id
        playable.slug = slug
        return playable
    }
}
