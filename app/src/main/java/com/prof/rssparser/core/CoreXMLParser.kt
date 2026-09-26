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

package com.prof.rssparser.core

import com.prof.rssparser.*
import com.prof.rssparser.utils.RSSKeywords
import com.prof.rssparser.utils.StadiusKeywords
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStreamReader
import java.io.Reader
import java.util.regex.Pattern

internal object CoreXMLParser {

    @Throws(XmlPullParserException::class, IOException::class)
    fun parseXML(xml: String): Channel {

        var channelTitle: String? = null
        var channelLink: String? = null
        var channelGUID: String? = null
        var channelDescription: String? = null
        var channelImage: Image? = Image()
        var channelLastBuildDate: String? = null
        var channelUpdatePeriod: String? = null
        val articleList = mutableListOf<Article>()
        var currentArticle = Article()
        var currentSeason : Season? = null
        val seasonList = mutableListOf<Season>()
        // This image url is extracted from the content and the description of the rss item.
        // It's a fallback just in case there aren't any images in the enclosure tag.
        var imageUrlFromContent: String? = null

        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = false

        val xmlPullParser = factory.newPullParser()
        val reader: Reader = InputStreamReader(ByteArrayInputStream(xml.trim().toByteArray()))

        xmlPullParser.setInput(reader)

        // A flag just to be sure of the correct parsing
        var insideItem = false
        var insideChannel = false
        var insideChannelImage = false
        var insideSeason = false

        var eventType = xmlPullParser.eventType

        // Start parsing the xml
        while (eventType != XmlPullParser.END_DOCUMENT) {

            // Start parsing the item
            if (eventType == XmlPullParser.START_TAG) {
                if (xmlPullParser.name.equals(RSSKeywords.RSS_CHANNEL, ignoreCase = true)) {
                    insideChannel = true

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM, ignoreCase = true)) {
                    insideItem = true
                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_CHANNEL_IMAGE, ignoreCase = true)) {
                    if (insideChannel && !insideItem) {
                        insideChannelImage = true
                    } else if (insideItem) {
                        currentArticle.image = xmlPullParser.nextText().trim()
                    }
                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_TITLE, ignoreCase = true)) {
                    if (insideChannel) {
                        when {
                            insideChannelImage -> {
                                channelImage?.title = xmlPullParser.nextText().trim()
                            }
                            insideItem -> {
                                currentArticle.title = xmlPullParser.nextText().trim()
                            }
                            else -> {
                                channelTitle = xmlPullParser.nextText().trim()
                            }
                        }
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_LINK, ignoreCase = true)) {
                    if (insideChannel) {
                        when {
                            insideChannelImage -> {
                                channelImage?.link = xmlPullParser.nextText().trim()
                            }
                            insideItem -> {
                                currentArticle.link = xmlPullParser.nextText().trim()
                            }
                            else -> {
                                channelLink = xmlPullParser.nextText().trim()
                            }
                        }
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_AUTHOR, ignoreCase = true)) {
                    if (insideItem) {
                        currentArticle.author = xmlPullParser.nextText().trim()
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_CATEGORY, ignoreCase = true)) {
                    if (insideItem) {
                        currentArticle.addCategory(xmlPullParser.nextText().trim())
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_THUMBNAIL, ignoreCase = true)) {
                    if (insideItem) {
                        currentArticle.image = xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_URL)
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_MEDIA_CONTENT, ignoreCase = true)) {
                    if (insideItem) {
                        currentArticle.image = xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_URL)
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_URL, ignoreCase = true)) {
                    if (insideChannelImage) {
                        channelImage?.url = xmlPullParser.nextText().trim()
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_SEASON, ignoreCase = true)) {
                    insideSeason = true;

                    if (insideSeason) {
                        val seasonName = xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_NAME)
                        val seasonNumber : Int = xmlPullParser.nextText()!!.toInt()
                        currentSeason = seasonList.find {
                            season -> season.number == seasonNumber
                        }
                        if (currentSeason == null) {
                            currentSeason = Season()
                            seasonList.add(currentSeason)
                        }
                        currentSeason.name = seasonName
                        currentSeason.number = seasonNumber
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_ITUNES_IMAGE, ignoreCase = true)) {
                    if (insideItem) {
                        currentArticle.image = xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_HREF)
                    } else if (insideChannel && !insideChannelImage) {
                        // Most real podcast feeds only carry a channel-level
                        // <itunes:image>, never the plain RSS <image><url>
                        // this parser otherwise reads - without this, almost
                        // every indexed podcast would come back with no
                        // artwork at all.
                        val href = xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_HREF)
                        if (!href.isNullOrBlank() && channelImage?.url.isNullOrBlank()) {
                            channelImage?.url = href
                        }
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_ITUNES_DURATION, ignoreCase = true)) {
                    if (insideItem) {
                        currentArticle.duration = parseItunesDuration(xmlPullParser.nextText().trim())
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_ITUNES_SUMMARY, ignoreCase = true)) {
                    // Fallback only: a real <description>/<content:encoded> always wins,
                    // whichever order they appear in (see the END_TAG-adjacent overwrite below).
                    val summary = xmlPullParser.nextText().trim()
                    if (insideItem) {
                        if (currentArticle.description.isNullOrBlank()) currentArticle.description = summary
                    } else if (insideChannel && !insideChannelImage) {
                        if (channelDescription.isNullOrBlank()) channelDescription = summary
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_ENCLOSURE, ignoreCase = true)) {
                    if (insideItem) {
                        val type = xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_TYPE)
                        if (type != null && type.contains("image")) {
                            // If there are multiple elements, we take only the first
                            if (currentArticle.image == null) {
                                currentArticle.image =
                                    xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_URL)
                            }
                        } else if (type != null && type.contains("audio")) {
                            // If there are multiple elements, we take only the first
                            if (currentArticle.audio == null) {
                                currentArticle.audio =
                                    xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_URL)
                            }
                        } else if (type != null && type.contains("video")) {
                            // If there are multiple elements, we take only the first
                            if (currentArticle.video == null) {
                                currentArticle.video =
                                    xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_URL)
                            }
                        }
                        if (type != null) {
                            val currentEnclosure = Enclosure()
                            currentEnclosure.url =
                                xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_URL)
                            currentEnclosure.contentType = type
                            currentArticle.enclosures.add(currentEnclosure)
                        }
                        articleList.add(currentArticle)
                        if (currentSeason != null) {
                            currentSeason.articles.add(currentArticle)
                        }
                    }
                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_SOURCE, ignoreCase = true)) {
                    if (insideItem) {
                        val sourceUrl = xmlPullParser.getAttributeValue(null, RSSKeywords.RSS_ITEM_URL)
                        val sourceName = xmlPullParser.nextText()
                        currentArticle.sourceName = sourceName
                        currentArticle.sourceUrl = sourceUrl
                    }
                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_DESCRIPTION, ignoreCase = true)) {
                    if (insideChannel) {
                        when {
                            insideItem -> {
                                val description = xmlPullParser.nextText()
                                currentArticle.description = description.trim()
                                imageUrlFromContent = getImageUrl(description)
                            }
                            insideChannelImage -> channelImage?.description = xmlPullParser.nextText().trim()
                            else -> channelDescription = xmlPullParser.nextText().trim()
                        }
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_CONTENT, ignoreCase = true)) {
                    if (insideItem) {
                        val content = xmlPullParser.nextText().trim()
                        currentArticle.content = content
                        imageUrlFromContent = getImageUrl(content)
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_PUB_DATE, ignoreCase = true)) {
                    if (insideItem) {
                        val nextTokenType = xmlPullParser.next()
                        if (nextTokenType == XmlPullParser.TEXT) {
                            currentArticle.pubDate = xmlPullParser.text.trim()
                        }
                        // Skip to be able to find date inside 'tag' tag
                        continue
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_TIME, ignoreCase = true)) {
                    if (insideItem) {
                        currentArticle.pubDate = xmlPullParser.nextText()
                    }

                } else if (xmlPullParser.name.equals(StadiusKeywords.STADIUS_ITEM_COLOR, ignoreCase = true)) {
                    if (insideItem) {
                        currentArticle.colorHex = xmlPullParser.nextText()
                    }

                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_GUID, ignoreCase = true)) {

                    if (insideItem) {
                        currentArticle.guid = xmlPullParser.nextText().trim()
                    }
                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_CHANNEL_LAST_BUILD_DATE, ignoreCase = true)) {
                    if (insideChannel) {
                        channelLastBuildDate = xmlPullParser.nextText().trim()
                    }
                } else if (xmlPullParser.name.equals(RSSKeywords.RSS_CHANNEL_UPDATE_PERIOD, ignoreCase = true)) {
                    if (insideChannel) {
                        channelUpdatePeriod = xmlPullParser.nextText().trim()
                    }
                }  else if (xmlPullParser.name.equals(RSSKeywords.RSS_ITEM_IMAGE_NEWS, ignoreCase = true)) {
                    if (insideItem) {
                        currentArticle.image = xmlPullParser.nextText().trim()
                    }
                }

            } else if (eventType == XmlPullParser.END_TAG && xmlPullParser.name.equals(RSSKeywords.RSS_ITEM, ignoreCase = true)) {
                // The item is correctly parsed
                insideItem = false
                if (currentArticle.image == null) {
                    currentArticle.image = imageUrlFromContent
                    imageUrlFromContent = null
                }
                currentArticle = Article()
            }
            else if (eventType == XmlPullParser.END_TAG && xmlPullParser.name.equals(RSSKeywords.RSS_CHANNEL, ignoreCase = true)) {
                // The channel is correctly parsed
                insideChannel = false
            } else if (eventType == XmlPullParser.END_TAG && xmlPullParser.name.equals(RSSKeywords.RSS_CHANNEL_IMAGE, ignoreCase = true)) {
                // The channel image is correctly parsed
                insideChannelImage = false
            }
            eventType = xmlPullParser.next()
        }

        // If channel image is empty, then set as null
        if (channelImage != null && channelImage.isEmpty()) {
            channelImage = null
        }
        seasonList.sortBy { it.number }
        return Channel(
            guid = channelGUID,
            title = channelTitle,
            link = channelLink,
            description = channelDescription,
            image = channelImage,
            lastBuildDate = channelLastBuildDate,
            updatePeriod = channelUpdatePeriod,
            articles = articleList,
            seasons = seasonList
     )
    }

    /**
     * Finds the first img tag and get the src as featured image
     *
     * @param input The content in which to search for the tag
     * @return The url, if there is one
     */
    private fun getImageUrl(input: String): String? {
        var url: String? = null
        val patternImg = Pattern.compile("(<img .*?>)")
        val matcherImg = patternImg.matcher(input)
        if (matcherImg.find()) {
            val imgTag = matcherImg.group(1)
            val patternLink = Pattern.compile("src\\s*=\\s*([\"'])(.+?)([\"'])")
            val matcherLink = patternLink.matcher(imgTag ?: "")
            if (matcherLink.find()) {
                url = matcherLink.group(2)?.trim()
            }
        }
        return url
    }

    /**
     * Parses an <itunes:duration> value into seconds. The tag is
     * inconsistently written in the wild as a plain second count ("1830"),
     * "MM:SS" or "HH:MM:SS" - see
     * https://podcasters.apple.com/support/823-podcast-requirements.
     */
    private fun parseItunesDuration(raw: String): Long? {
        if (raw.isBlank()) return null
        if (!raw.contains(':')) return raw.toLongOrNull()
        val parts = raw.split(':').map { it.toLongOrNull() }
        if (parts.any { it == null } || parts.size !in 2..3) return null
        return parts.fold(0L) { acc, part -> acc * 60 + part!! }
    }
}
