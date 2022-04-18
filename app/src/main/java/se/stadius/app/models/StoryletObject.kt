package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

class StoryletObject : Node() {
    var theme : String = "dark"
    var canvasObject: CanvasObject? = null
}