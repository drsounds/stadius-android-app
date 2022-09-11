package se.stadius.app.models

class Transcript : Entity() {
    var text: String = ""
    var episode: Episode? = null
}
