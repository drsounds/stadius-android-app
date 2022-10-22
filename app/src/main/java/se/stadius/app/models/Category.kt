package se.stadius.app.models

class Category : CanvasObject() {
  var categories : MutableList<Category> = mutableListOf()
  var shows : MutableList<Show> = mutableListOf()
  var episodes : MutableList<Episode> = mutableListOf()
  var publishers : MutableList<Publisher> = mutableListOf()
  var categoryType : String = ""
}