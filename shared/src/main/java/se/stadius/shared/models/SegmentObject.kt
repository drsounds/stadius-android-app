package se.stadius.shared.models

import androidx.compose.ui.graphics.Color
import se.stadius.shared.utils.colorFromHTML

class SegmentObject : Node() {
    var theme : String = "dark"
    var canvasObject: CanvasObject? = null
}