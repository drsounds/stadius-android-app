package se.stadius.app.models

open class Playable : Entity() {
    var enclosure: Enclosure? = null
    var enclosures: MutableList<Enclosure> = mutableListOf()
    var season: Season? = null
    var show: Show? = null
    var isSaved : Boolean = false
    var number: Int = 0
    var position : Long = 0L
    var duration : Long = 0L
    var visual : Enclosure? = null
    var mVisualObject : CanvasObject? = null
    fun toPlayable() : Playable {
        val playable = Playable()
        playable.name = name
        playable.imageUrl = imageUrl
        playable.season = season
        playable.show = show
        playable.id = id
        playable.position = position
        playable.duration = duration
        playable.isSaved = this.isSaved
        return playable
    }
    val visualObject: CanvasObject? get() {
        if (mVisualObject == null) {
            val canvasObject = CanvasObject()
            canvasObject.url = visual!!.url
            canvasObject.body = visual!!.body
            mVisualObject = canvasObject
        }
        return mVisualObject
    }
    var segments : MutableList<Segment> = mutableListOf()
}
