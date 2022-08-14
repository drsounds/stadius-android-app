package se.stadius.app.models

<<<<<<< HEAD
data class Enclosure(
    var id: String?,
    var name : String?,
    var contentType : String?,
    var url: String?,
    var episode: Episode?,
    var license: License?
)
=======
class Enclosure : Node() {
    var contentType : String = ""
    var episode: Episode? = null
    var license: License? = null
}
>>>>>>> 4f0a7d0c4cfa564ab1471e4ffe6ab47d2c765429
