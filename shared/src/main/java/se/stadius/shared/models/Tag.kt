package se.stadius.shared.models

class Tag : Node() {
    var episodes : MutableList<Episode> = mutableListOf()
    var shows : MutableList<Show> = mutableListOf()
}
