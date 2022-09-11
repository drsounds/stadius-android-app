package se.stadius.app.models

import se.stadius.app.models.Entity
import se.stadius.app.models.Playable
import se.stadius.app.models.PlayerItem

data class PlayerState(
    var playable : Playable,
    var position : Long,
    var duration : Long,
    var playableContext: Entity? = null
)