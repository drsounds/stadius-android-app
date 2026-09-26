/*
*   Copyright 2016 Marco Gomiero
*
*   Licensed under the Apache License, Version 2.0 (the "License");
*   you may not use this file except in compliance with the License.
*   You may obtain a copy of the License at
*
*       http://www.apache.org/licenses/LICENSE-2.0
*
*   Unless required by applicable law or agreed to in writing, software
*   distributed under the License is distributed on an "AS IS" BASIS,
*   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
*   See the License for the specific language governing permissions and
*   limitations under the License.
*
*/

package com.prof.rssparser

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML
import java.io.Serializable
import java.lang.reflect.Array.get
import java.text.SimpleDateFormat
import java.util.*

data class Article(
        var guid: String? = null,
        var title: String? = null,
        var author: String? = null,
        var link: String? = null,
        var pubDate: String? = null,
        var description: String? = null,
        var content: String? = null,
        var image: String? = null,
        var audio: String? = null,
        var video: String? = null,
        var sourceName: String? = null,
        var sourceUrl: String? = null,
        var colorHex: String? = null,
        // Seconds, parsed from <itunes:duration> (either a plain second count
        // or an HH:MM:SS/MM:SS clock string) - see CoreXMLParser.
        var duration: Long? = null,

        private var _categories: MutableList<String> = mutableListOf()
): Serializable {
    val color : Color
      get() : Color {
      return colorFromHTML(colorHex)
    }
        private var _enclosures: MutableList<Enclosure> = mutableListOf()

    val enclosures: MutableList<Enclosure>
        get() = _enclosures

    val categories: MutableList<String>
        get() = _categories

    fun addCategory(category: String) {
        _categories.add(category)
    }
    fun addEnclosure(enclosure: Enclosure) {
        _enclosures.add(enclosure)
    }
    fun isSpringEpisode() : Boolean {
        if (this.getPubDate() != null) {
            return this.getPubDate()!!.month < 6;
        }
        return false
    }
    fun isAutumnEpisode() : Boolean {
        if (this.getPubDate() != null) {
            return this.getPubDate()!!.month > 6;
        }
        return false
    }
    fun getSeasonPart() : String {
        if (isAutumnEpisode()) {
            return "autumn"
        }
        if (isSpringEpisode()) {
            return "spring"
        }
        return "unknown"
    }
    fun getPubDate() : Date? {
        if (this.pubDate == null) return null
        val format = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH)
        return format.parse(this.pubDate!!)

    }
}