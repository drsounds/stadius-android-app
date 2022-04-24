package se.stadius.app.models

import java.util.Date

data class Favorite(
    var id: String?,
    var node: Node?,
    var deleted: Date?
)
