package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

class Segment : Node() {
    var enclosure : Enclosure? = null
    var episode : Episode? = null
    var isVisual : Boolean = false
    var segmentType : String = "segment"
    var canvasObject: CanvasObject? = null
}
