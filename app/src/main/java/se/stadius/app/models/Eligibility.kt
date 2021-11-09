package se.stadius.app.models

data class Eligibility(
    val memberships : MutableList<String> = mutableListOf(),
    val playable : Boolean = false,
    val downloadable : Boolean = false
)
