package se.stadius.shared.models

open class Segment : PlayableCreativeNode() {
    var creative : CreativeNode?
        get() {
            return belongsTo as CreativeNode?
        }
        set(value) {
            belongsTo = value
        }
    override var imageUrl: String?
        get() {
            return if (_imageUrl != null) {
                _imageUrl!!
            } else if (creative != null) {
                creative!!.imageUrl
            } else {
                "https://via.placeholder.com/150/000000/FFFFFF/?text=Skyloft"
            }
        }
        set(value)
        {
            _imageUrl = value
        }
    var isVisual : Boolean = false
    var segmentType : String = "segment"
    var canvasObject: CanvasObject? = null
    var objects: MutableList<SegmentObject> = mutableListOf()
}
