package se.stadius.app.models

class Tag : Node() {
    var episodes : MutableList<Episode> = mutableListOf()
    var shows : MutableList<Show> = mutableListOf()
}
