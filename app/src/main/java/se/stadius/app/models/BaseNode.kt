package se.stadius.app.models

import java.util.Date

open class BaseNode {
  var id: String = ""
  var slug: String? = null
  var deleted: Date? = null
}