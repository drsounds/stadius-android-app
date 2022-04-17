package se.stadius.app.models

data class Publisher(
    var id: String?,
    var name : String?,
    var url : String?,
    var email : String?,
    var termsOfUseUrl: String?,
    var privacyPolicyUrl: String?
) {
    var shows: MutableList<Show> = mutableListOf()
}
