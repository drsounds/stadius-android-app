package se.stadius.app.models

class Hub : Entity() {
  var sponsor : Sponsor? = null
  var objects: MutableList<CanvasObject> = mutableListOf()
  var subType: String = ""
}