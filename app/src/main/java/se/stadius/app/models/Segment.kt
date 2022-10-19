package se.stadius.app.models

open class Segment<T : ConsumableCreativeNode> : PlayableCreativeNode() {
    var _creative : T? = null
    var creative : T?
        get() {
            return _creative
        }
        set(value) {
            _creative = value
        }
    var isVisual : Boolean = false
    var segmentType : String = "segment"
    var canvasObject: CanvasObject? = null
    var objects: MutableList<SegmentObject> = mutableListOf()
}
