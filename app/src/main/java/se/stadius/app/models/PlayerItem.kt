package se.stadius.app.models

data class PlayerItem(
    val name : String,
    val authorName : String,
    val authorUri : String,
    val contextName : String,
    val contextUri : String,
    val uri : String,

    val imageUrl : String?,
    val mediaUrl : String,
    val mediaContentType : String?,
    var segments: MutableList<Segment> = mutableListOf()
)
