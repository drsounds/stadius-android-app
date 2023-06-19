package se.stadius.shared.models

class SearchResult : Node() {
  var q : String = ""
  var shows: MutableList<Show> = mutableListOf()
  var books: MutableList<Book> = mutableListOf()
  var episodes: MutableList<Episode> = mutableListOf()
  var publishers: MutableList<Publisher> = mutableListOf()
  var segments: MutableList<Segment> = mutableListOf()
  var categories : MutableList<Category> = mutableListOf()
  var playlists : MutableList<Playlist> = mutableListOf()
  var tracks : MutableList<Track> = mutableListOf()
  var releases : MutableList<Release> = mutableListOf()
}