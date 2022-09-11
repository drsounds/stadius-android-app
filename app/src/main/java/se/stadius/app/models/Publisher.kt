package se.stadius.app.models

class Publisher(
) : Entity() {
    var shows: MutableList<Show> = mutableListOf()
    var email : String? = null
    var termsOfUseUrl: String? = null
    var privacyPolicyUrl: String? = null
}
