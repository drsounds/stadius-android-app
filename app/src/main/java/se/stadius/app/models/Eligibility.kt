package se.stadius.app.models

class Eligibility : Entity() {
    var memberships: MutableList<String> = mutableListOf()
    var playable: Boolean = false
    var downloadable: Boolean = false
}