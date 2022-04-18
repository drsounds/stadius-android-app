package se.stadius.app.models

class Creator : Node() {
    var shows : MutableList<Show> = mutableListOf()
    var episodes: MutableList<Episode> = mutableListOf()
}
