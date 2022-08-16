package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

class Segment : Playable() {
    var episode : Episode? = null
    var isVisual : Boolean = false
    var segmentType : String = "segment"
    var canvasObject: CanvasObject? = null
    var objects: MutableList<SegmentObject> = mutableListOf()
}
