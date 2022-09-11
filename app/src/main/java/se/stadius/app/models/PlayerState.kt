package se.stadius.app.models

data class PlayerState(
    var playable : Playable,
    var position : Long,
    var duration : Long,
    var playableContext: Entity? = null
)