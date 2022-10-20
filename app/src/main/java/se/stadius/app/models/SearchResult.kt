package se.stadius.app.models

class SearchResult : BaseNode() {
  var q : String = ""
  var creators: MutableList<Creator> = mutableListOf()
  var shows: MutableList<Show> = mutableListOf()
  var books: MutableList<Book> = mutableListOf()
  var episodes: MutableList<Episode> = mutableListOf()
  var publishers: MutableList<Publisher> = mutableListOf()
  var segments: MutableList<Segment> = mutableListOf()
}