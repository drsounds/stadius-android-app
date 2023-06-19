package se.stadius.shared.models

import androidx.compose.ui.graphics.Color
import se.stadius.shared.utils.colorFromHTML

open class Hub : CanvasObject() {
  var parent: Hub? = null
  var hubType: String?
    get() {
      return subType
    }
    set(value) {
      subType = value
    }
  var hubs: MutableList<Hub>
    get() {
      return objects as MutableList<Hub>
    }
    set(value) {
      objects = value as MutableList<CanvasObject>
    }
}