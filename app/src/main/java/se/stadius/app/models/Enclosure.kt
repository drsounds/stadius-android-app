package se.stadius.app.models

data class Enclosure(
    val name : String?,
    val contentType : String?,
    val url: String?,
    val episode: Episode?,
    val license: License?,
    val duration: Long
)