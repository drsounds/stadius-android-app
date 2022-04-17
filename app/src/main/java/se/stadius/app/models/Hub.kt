package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

data class Hub(
  var name : String?,
  var colorHex : String?,
  var type : String?,
  var description: String?,
  var colorScheme: ColorScheme?,
  var subType: String?,
  var imageUrl: String?,
  var uri: String?,
  var sponsor : Sponsor?
) {
  var objects: MutableList<CanvasObject> = mutableListOf()
  val color : Color get() : Color {
      return colorFromHTML(colorHex)
  }
}