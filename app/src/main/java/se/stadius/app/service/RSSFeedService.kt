package se.stadius.app.service

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import com.prof.rssparser.Parser
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.*

class RSSFeedService {
    suspend fun loadPodcast(url: String, context : Context) : Show {
        val parser = Parser
            .Builder()
            .context(context)
            .charset(Charset.forName("UTF-8"))
            .build()
        val channel = parser.getChannel(url)
        val imageUrl = channel.image?.url
        val image : ImageBitmap? = null
        val show = Show(
            name = channel.title,
            description = channel.description,
            imageUrl = imageUrl,
            color = channel.color,
            url = url,
            membershipUrl = "",
            tokenUrl = "",
            privacyPolicyUrl = "",
            termsOfUseUrl = "",
            image = image,
            publisher = null
        )
        if (channel.seasons.count() > 0) {
            for (_season in channel.seasons) {
                val season = Season(
                    name = _season.name!!,
                    number = _season.number,
                    description = "",
                    id = _season.number.toString(),
                    imageUrl = channel.image?.url,
                    show = show,
                    color = _season.color,
                    url = "${url}#season=1"
                )
                var i: Int = 0
                for (item in _season.articles) {
                    var imageUrl2 = item.image
                    if (imageUrl2 == null) {
                        imageUrl2 = imageUrl
                    }
                    var published = Date()
                    if (item.pubDate != null) {
                        val format = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH)
                        published = format.parse(item.pubDate!!)
                    }
                    val episode = Episode(
                        number = i,
                        id = item.guid,
                        name = item.title,
                        description = item.description,
                        color = item.color,
                        imageUrl = imageUrl2,
                        season = season,
                        url = "${url}#episode=" + item.guid,
                        published = published,
                        sponsor = null,
                        eligibility = null,
                        location = null,
                        image = null
                    )
                    for (_enclosure in item.enclosures) {
                        val enclosure = Enclosure(
                            name = "",
                            contentType = _enclosure.contentType,
                            url = _enclosure.url,
                            license = null,
                            episode = episode
                        )
                        episode.enclosures.add(enclosure)
                    }
                    i += 1
                    season.episodes.add(episode)
                    show.episodes.add(episode)
                }
                show.seasons.add(season)
            }
        } else {
            var  season = Season(
                name = "Other episodes",
                number = 0,
                description = "Other",
                id = "0",
                imageUrl = channel.image?.url,
                show = show,
                color = "#0077ff",
                url = "${url}#season=1"
            )
            var i = 0
            var seasonNumber = 0
            var currentSeason : String? = null;
            for (item in channel.articles) {
                if (item.getPubDate() != null) {
                    if (item.getSeasonPart() != currentSeason) {
                        currentSeason = item.getSeasonPart()
                        val year = item.getPubDate()!!.year + 1900
                        val seasonId = "${currentSeason}${year}"
                        season = Season(
                            name = "${currentSeason} ${year}",
                            number = seasonNumber,
                            description = "${currentSeason} ${year}",
                            id =  seasonId,
                            imageUrl = channel.image?.url,
                            show = show,
                            color = "#0077ff",
                            url = "${url}#season=" + seasonId
                        )
                        show.seasons.add(season)
                    }
                }
                var imageUrl2 = item.image
                if (imageUrl2 == null) {
                    imageUrl2 = imageUrl
                }
                var published = Date()
                if (item.pubDate != null) {
                    val format = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH)
                    published = format.parse(item.pubDate!!)
                }
                val episode = Episode(
                    number = i,
                    id = item.guid,
                    name = item.title,
                    description = item.description,
                    color = item.color,
                    imageUrl = imageUrl2,
                    season = season,
                    url = "${url}#episode=" + item.guid,
                    published = published,
                    sponsor = null,
                    eligibility = null,
                    location = null,
                    image = null
                )
                for (_enclosure in item.enclosures) {
                    val enclosure = Enclosure(
                        name = "",
                        contentType = _enclosure.contentType,
                        url = _enclosure.url,
                        license = null,
                        episode = episode
                    )
                    episode.enclosures.add(enclosure)
                }
                season.episodes.add(episode)
                show.episodes.add(episode)
                i += 1
            }
            show.seasons.add(season)
        }
        return show
    }
}