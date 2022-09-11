package se.stadius.app.models

class CanvasObject : Entity() {
    var subType: String? = null
    var theme: String? = "light"
    var objects: MutableList<CanvasObject> = mutableListOf()
    var sponsor: Sponsor? = null
    var body: String? = null
}