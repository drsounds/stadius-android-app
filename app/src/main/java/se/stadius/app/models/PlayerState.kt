import se.stadius.app.models.Enclosure

data class PlayerState(
    var enclosure : Enclosure? = null,
    var position : Long = 0,
    var duration : Long = 0
)