package se.stadius.app.models

data class Segment(
    var name : String = "",
    var position: Long = 0,
    var enclosure : Enclosure? = null,
    var episode : Episode? = null,
    var episode_id: String? = null,
    var enclosure_id: String? = null,
    var duration: Long = 0,
    var canvasObject: CanvasObject? = null
)
