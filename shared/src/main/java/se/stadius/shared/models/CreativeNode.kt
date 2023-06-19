package se.stadius.shared.models

import java.util.*

open class CreativeNode : Node() {
    var isSaved: Boolean = false
    var publisher : Publisher? = null // URL to
    var released: Date? = null
    var visual : Enclosure? = null
    var _visualObject : CanvasObject? = null

    val visualObject: CanvasObject? get() {
        if (_visualObject == null) {
            val canvasObject = CanvasObject()
            canvasObject.url = visual!!.url
            canvasObject.body = visual!!.body
            _visualObject = canvasObject
        }
        return _visualObject
    }
}