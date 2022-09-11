package se.stadius.app.models

open class PlayerItem {
    var playable: Playable? = null
    var number: Int = 0
    val segments get() : MutableList<Segment>? {
        if (playable?.segments != null) {
            return playable?.segments
        }
        return null
    }
    var context: Entity? = null
    val uri get() : String {
        if (playable?.uri != null) {
            return playable!!.uri!!
        }
        return "stadius:undefined"
    }
    val contextName get() : String {
        if (context?.name != null) {
            return context?.name!!
        }
        return "Context name"
    }
    val contextUri get() : String {
        if (context?.uri != null) {
            return context!!.uri!!
        }
        return "skyloft:undefined"
    }
    val name get() : String {
        if (playable?.name != null) {
            return playable!!.name
        }
        return "No name"
    }
    val imageUrl get() : String {
        if (playable?.imageUrl != null) {
            return playable!!.imageUrl!!
        }
        if (context?.imageUrl != null) {
            return context!!.imageUrl!!
        }
        return ""
    }
}
