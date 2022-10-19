package se.stadius.app.models

open class PlayableCreativeNode : ConsumableCreativeNode() {
    var number: Int = 0
    var position : Long = 0L
    var duration : Long = 0L
    var visual : Enclosure? = null
    var _visualObject : CanvasObject? = null
    var _belongsToContext : Node? = null
    open var belongsToContext : Node?
        get() {
            return _belongsToContext
        }
        set(value) {
            _belongsToContext = value
        }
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
