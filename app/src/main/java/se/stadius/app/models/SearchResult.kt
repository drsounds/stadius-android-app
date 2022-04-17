package se.stadius.app.models

data class SearchResult(
  var q : String?
) {
  var creators: MutableList<Creator> = mutableListOf()
  var shows: MutableList<Show> = mutableListOf()
  var episodes: MutableList<Episode> = mutableListOf()
  var publishers: MutableList<Publisher> = mutableListOf()
}