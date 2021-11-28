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
                val rssUrl = Base64.getDecoder().decode(parts[2].toByteArray()).toString(charset("uf8"))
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
                feedUris.add("stadius:show:" + Base64.getEncoder().encodeToString("https://anchor.fm/autismpodden".toByteArray()))
                feedUris.add("stadius:show:" + Base64.getEncoder().encodeToString("https://anchor.fm/astralpodden".toByteArray()))
                val episodes : MutableList<Episode> = mutableListOf()
                for (i in 0..feedUris.count()) {
                    val feedUri = feedUris.random()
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