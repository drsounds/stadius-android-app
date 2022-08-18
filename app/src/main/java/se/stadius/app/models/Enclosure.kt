package se.stadius.app.models

class Enclosure : Node() {
    var contentType : String = ""
    var episode: Episode? = null
    var license: License? = null
    var book: Book? = null
    var body: String? = null
}