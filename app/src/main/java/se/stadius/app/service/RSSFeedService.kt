package se.stadius.app.service

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import com.prof.rssparser.Parser
import com.squareup.picasso.Picasso
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import java.nio.charset.Charset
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
            url = url,
            image = image
        )

        val season = Season(
            name = "1",
            number = 1,
            description = "",
            id = "1",
            imageUrl = channel.image?.url,
            show = show,
            url = "${url}#season=1"
        )
        var i : Int = 0
        for (item in channel.articles) {
            var imageUrl2 = item.image
            if (imageUrl2 == null) {
                imageUrl2 = channel.image?.url
            }
            val episode = Episode(
                number=i,
                id = item.guid,
                name = item.title,
                description = item.description,
                color = "#0077ff",
                imageUrl = imageUrl2,
                season =season,
                url = "${url}#episode=" + item.guid,
                published = Date(),
                image = null
            )
            for (_enclosure in item.enclosures) {
                val enclosure = Enclosure(
                    name = _enclosure.name,
                    contentType = _enclosure.contentType,
                    url = _enclosure.url,
                    episode = episode
                )
                episode.enclosures.add(enclosure)
            }
            i += 1
            season.episodes.add(episode)
            show.episodes.add(episode)
        }
        show.seasons.add(season)
        return show
    }
}