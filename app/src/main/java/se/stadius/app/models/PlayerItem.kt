package se.stadius.app.models

open class PlayerItem : Node() {
    var authorName: String = ""
    var authorUri: String = ""
    var contextName: String = ""
    var contextUri: String = ""
    var mediaUrl: String? = null
    var mediaContentType: String = "unknown"
    var segments: MutableList<Segment> = mutableListOf()
}
