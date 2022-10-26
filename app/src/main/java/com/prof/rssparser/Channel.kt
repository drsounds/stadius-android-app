package com.prof.rssparser

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML
import java.io.Serializable

data class Channel(
        val guid: String? = null,
        val title: String? = null,
        val link: String? = null,
        val description: String? = null,
        val image: Image? = null,
        val lastBuildDate: String? = null,
        val updatePeriod: String? = null,
        val articles: MutableList<Article> = mutableListOf(),
        val seasons: MutableList<Season> = mutableListOf(),
        var colorHex: String? = null
): Serializable {
        val color : Color
                get() : Color {
                return colorFromHTML(colorHex)
        }
}