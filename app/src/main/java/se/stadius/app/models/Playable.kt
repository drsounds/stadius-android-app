package se.stadius.app.models

import java.lang.reflect.Array.get

open class Playable : Node() {
    var enclosure: Enclosure? = null
    var enclosures: MutableList<Enclosure> = mutableListOf()
    var isSaved : Boolean = false
    var number: Int = 0
    var position : Long = 0L
    var duration : Long = 0L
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
    var segments : MutableList<Segment> = mutableListOf()
}
