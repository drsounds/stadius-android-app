import se.stadius.app.models.Enclosure
import se.stadius.app.models.PlayerItem

data class PlayerState(
    var item : PlayerItem,
    var position : Long,
    var duration : Long
)