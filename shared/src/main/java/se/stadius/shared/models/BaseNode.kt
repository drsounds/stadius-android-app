package se.stadius.shared.models

import java.util.Date

open class BaseNode {
  var id: String = ""
  var slug: String = ""
  var deleted: Date? = null
}