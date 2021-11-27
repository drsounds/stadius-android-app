package se.stadius.app.models

data class Tag(
    var name : String = "",
    var id : String = "",
) {
    var episodes : MutableList<Episode> = mutableListOf()
    var shows : MutableList<Show> = mutableListOf()
}
