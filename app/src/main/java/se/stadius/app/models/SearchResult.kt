package se.stadius.app.models

class SearchResult : Node() {
  var q : String = ""
  var creators: MutableList<Creator> = mutableListOf()
  var shows: MutableList<Show> = mutableListOf()
  var books: MutableList<Book> = mutableListOf()
  var episodes: MutableList<Episode> = mutableListOf()
  var publishers: MutableList<Publisher> = mutableListOf()
}