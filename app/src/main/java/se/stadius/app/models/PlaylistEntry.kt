package se.stadius.app.models

data class PlaylistEntry (
    var id : String = "",
    var nodeId: String = "",
    var nodeType: String = "",
    var node: Node? = null
)