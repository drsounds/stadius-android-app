package se.stadius.app.models

data class Enclosure(
    var name : String?,
    var contentType : String?,
    var url: String?,
    var episode: Episode?,
    var license: License?
) {
    var id: String? = ""
    var show_id : String? = ""
    var episode_id : String? = ""
}