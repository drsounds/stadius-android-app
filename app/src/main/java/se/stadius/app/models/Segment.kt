package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

data class Segment(
    var id: String = "",
    var name : String = "",
    var position: Long = 0,
    var colorHex: String? = null,
    var enclosure : Enclosure? = null,
    var description: String? = "",
    var imageUrl: String? ="",
    var episode : Episode? = null,
    var episode_id: String? = null,
    var enclosure_id: String? = null,
    var isVisual : Boolean = false,
    var duration: Long = 0,
    var segmentType : String? = "segment",
    var canvasObject: CanvasObject? = null
) {
    val color : Color
        get() : Color {
        return colorFromHTML(colorHex)
    }
}
