package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

class Hub : Node() {
  var sponsor : Sponsor? = null
  var objects: MutableList<CanvasObject> = mutableListOf()
  var subType: String = ""
}