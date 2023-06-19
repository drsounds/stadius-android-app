package se.stadius.shared.models

class Eligibility : Node() {
    var memberships: MutableList<String> = mutableListOf()
    var playable: Boolean = false
    var downloadable: Boolean = false
}