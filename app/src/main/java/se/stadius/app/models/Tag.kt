package se.stadius.app.models

class Tag : Entity() {
    var episodes : MutableList<Episode> = mutableListOf()
    var shows : MutableList<Show> = mutableListOf()
}
