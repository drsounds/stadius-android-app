package se.stadius.app.models

open class PlayableCreativeNode : ConsumableCreativeNode() {
    var number: Int = 0
    var position : Long = 0L
    var duration : Long = 0L
    val isPlayable : Boolean
        get() {
            return (enclosure?.url != null)
        }
}
