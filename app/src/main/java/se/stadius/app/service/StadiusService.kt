package se.stadius.app.service

import android.content.Context
import se.stadius.app.models.CanvasObject
import se.stadius.app.models.Discover
import se.stadius.app.models.Episode
import se.stadius.app.models.Show
import java.util.*

class StadiusService {
    suspend fun getRSSFeed(uriString: String, context : Context) : Show? {
        val parts = uriString.split(':')
        if (parts[0] == "stadius") {
            if (parts[1] == "show") {
                val rssUrl = Base64.getDecoder().decode(parts[2].toByteArray()).toString(charset("utf8"))
                return RSSFeedService().getPodcast(rssUrl, context)
            }
        }
        return null
    }
    suspend fun getDiscover(uriString: String, context : Context) : Discover? {
        val parts = uriString.split(':')
        if (parts[0] == "stadius") {
            if (parts[1] == "discover") {
                val discover = Discover(
                    episodes=mutableListOf()
                )

                // TODO add saved podcasts

                val feedUris : MutableList<String> = mutableListOf()
                feedUris.add("stadius:show:" + Base64.getEncoder().encodeToString("https://feeds.soundcloud.com/users/soundcloud:users:1048076557/sounds.rss".toByteArray()))
                feedUris.add("stadius:show:" + Base64.getEncoder().encodeToString("https://anchor.fm/s/67950a8/podcast/rss".toByteArray()))
                feedUris.add("stadius:show:" + Base64.getEncoder().encodeToString("https://anchor.fm/s/57afcd8/podcast/rss".toByteArray()))
                val episodes : MutableList<Episode> = mutableListOf()
                for (feedUri in feedUris) {
                    val show = this.getRSSFeed(feedUri, context)
                    if (show != null) {
                        val episode = show.episodes.random()
                        episodes.add(episode)
                    }
                }
                discover.episodes.addAll(episodes)

                if (false) {
                    val externalDiscover = DiscoverService().getDiscover("", "SV")
                    if (externalDiscover != null) {
                        discover.episodes.addAll(externalDiscover!!.episodes)
                    }
                }
                discover.episodes.shuffle()
                return discover
            }
        }
        return null
    }
    fun getBrowse(uriString: String, q : String = ""): CanvasObject?  {
        val parts = uriString.split(':')
        if (parts[0] == "stadius") {
            if (parts[1] == "view") {
                val path = parts.subList(2, parts.count()).joinToString("/")
                val obj = BrowseService().getBrowse("https://api.nplay.se/${path}.json?q=" + q)
                return obj
            }
        }
        return null
    }
}