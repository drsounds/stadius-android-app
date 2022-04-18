package se.stadius.app.models

data class Category (
  var id: String? = null,
  var name: String? = null,
  var type: String? = null,
) {
  var categories : MutableList<Category> = mutableListOf()
  var shows : MutableList<Show> = mutableListOf()
  var episodes : MutableList<Episode> = mutableListOf()
  var creators : MutableList<Creator> = mutableListOf()
  var publishers : MutableList<Publisher> = mutableListOf()
}