package se.stadius.shared.models

class Publisher(
) : Node() {
    var shows: MutableList<Show> = mutableListOf()
    var email : String? = null
    var termsOfUseUrl: String? = null
    var privacyPolicyUrl: String? = null
}
