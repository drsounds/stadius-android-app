package se.stadius.app.models

data class Enclosure(
    var id: String?,
    var name : String?,
    var contentType : String?,
    var url: String?,
    var episode: Episode?,
    var license: License?
)