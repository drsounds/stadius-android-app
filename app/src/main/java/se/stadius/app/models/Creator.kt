package se.stadius.app.models

class Creator : Entity() {
    var shows : MutableList<Show> = mutableListOf()
    var episodes: MutableList<Episode> = mutableListOf()
}
