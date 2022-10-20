package se.stadius.app.models

open class Segment : PlayableCreativeNode() {
    var _creative : CreativeNode? = null
    var creative : CreativeNode?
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
