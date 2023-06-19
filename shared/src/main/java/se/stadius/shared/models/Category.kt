package se.stadius.shared.models

import android.util.Log

class Category : CanvasObject() {
  var categories : MutableList<Category> = mutableListOf()
  var shows : MutableList<Show> = mutableListOf()
  var episodes : MutableList<Episode> = mutableListOf()
  var publishers : MutableList<Publisher> = mutableListOf()
  var categoryType : String = ""
  override var canvasObjectType: String
    get() {
      return categoryType
    }
    set(value) {
      categoryType = value
    }
  override var objects: MutableList<CanvasObject>
    get() {
      return categories as MutableList<CanvasObject>
    }
    set(value) {
      categories = value as MutableList<Category>
    }
}