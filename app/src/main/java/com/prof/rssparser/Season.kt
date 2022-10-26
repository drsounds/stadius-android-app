package com.prof.rssparser

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

data class Season(
    var number : Int = 0,
    var name : String? = null,
    var colorHex: String? = null,
    val articles: MutableList<Article> = mutableListOf()
) {
    val color : Color
        get() : Color {
        return colorFromHTML(colorHex)
    }
}