package se.stadius.app.models

data class PlayerState(
    var playable : PlayableCreativeNode,
    var position : Long,
    var duration : Long,
    var playableContext: Node? = null
)