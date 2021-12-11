package se.stadius.app.models

data class Enclosure(
    val name : String?,
    val contentType : String?,
    val url: String?,
    val episode: Episode?,
    val license: License?
) {
    var id: String? = ""
    var show_id : String? = ""
    var episode_id : String? = ""
}