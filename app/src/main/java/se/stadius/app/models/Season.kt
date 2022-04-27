package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML


 class Season : Node() {
    var number: Int = 0
    var show: Show? = null
    var isExpanded: Boolean = true
    var episodes: MutableList<Episode> = mutableListOf()
}