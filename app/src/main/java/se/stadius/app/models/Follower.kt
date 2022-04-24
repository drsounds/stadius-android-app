package se.stadius.app.models

import java.util.*

data class Follower(
    var id: String,
    var node: Node?,
    var deleted: Date?
)