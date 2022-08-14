package se.stadius.app.repositories

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.ImageBitmap
import androidx.preference.PreferenceManager
import com.google.gson.Gson
import com.prof.rssparser.Parser
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.*

class ShowRepository {
    suspend fun loadPodcast(url: String, context : Context) : Show {
        val sharedPref = context.getSharedPreferences("prefs", Context.MODE_PRIVATE)
        /*val strShow = sharedPref.getString("stadius:show:" + Base64.getEncoder().encodeToString(url.toByteArray()), null)
        if (strShow != null) {
            val gson = Gson()
            val localShow = gson.fromJson(strShow, Show::class.java)
            if (localShow != null && localShow.received.time - Date().time < 1000) {
                return localShow
            }
        }*/
        val parser = Parser
            .Builder()
            .context(context)
            .charset(Charset.forName("UTF-8"))
            .build()
        val channel = parser.getChannel(url)
        val imageUrl = channel.image?.url
        val image : ImageBitmap? = null
        val show = Show()
        show.id = Base64.getEncoder().encodeToString(url.toByteArray())
        show.name = channel.title!!
        show.description = channel.description!!
        show.imageUrl = imageUrl
        show.colorHex = channel.colorHex!!
        show.url = url
        show.uri = "stadius:show:" + Base64.getEncoder().encodeToString(url.toByteArray())
        //show.membershipUrl = ""
        //show.tokenUrl = ""
        //show.privacyPolicyUrl = ""
        //show.termsOfUseUrl = ""
        show.publisher = null
        //show.received = Date()
        channel.articles.sortWith {
            a, b ->
            if (a.getPubDate() != null && b.getPubDate() != null) {
                 -a.getPubDate()!!.compareTo(b.getPubDate())
            } else {
                0
            }
        }
        if (channel.seasons.count() > 0) {
            for (_season in channel.seasons) {
                val season = Season()
                season.name = _season.name!!
                season.number = _season.number
                season.description = ""
                season.id = _season.number.toString()
                season.imageUrl = channel.image?.url
                season.show = show
                season.colorHex = _season.colorHex!!
                season.url = "${url}#season=1"
                season.uri = show.uri + ":season:" + _season.number.toString()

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
                    val episode = Episode()
                    season.number = i
                    season.id = item.guid!!
                    season.name = item.title!!
                    season.description = item.description!!
                    season.colorHex = item.colorHex!!
                    season.imageUrl = imageUrl2
                    //season.season = season
                    season.url = "${url}#episode=" + item.guid
                    /*season.published = published
                    season.sponsor = null
                    season.eligibility = null
                    season.location = null*/
                    season.uri = show.uri + ":episode:" + Base64.getEncoder().encodeToString(item.guid!!.toByteArray())

                    for (_enclosure in item.enclosures) {
<<<<<<< HEAD
                        val enclosure = Enclosure(
                            id=_enclosure.url,
                            name = "",
                            contentType = _enclosure.contentType,
                            url = _enclosure.url,
                            license = null,
                            episode = episode
                        )
=======
                        val enclosure = Enclosure()
                        enclosure.name = ""
                        enclosure.contentType = _enclosure.contentType!!
                        enclosure.url = _enclosure.url
                        enclosure.license = null
                        enclosure.episode = episode

>>>>>>> 4f0a7d0c4cfa564ab1471e4ffe6ab47d2c765429
                        episode.enclosures.add(enclosure)
                    }
                    i += 1
                    season.episodes.add(episode)
                    show.episodes.add(episode)
                }
                show.seasons.add(season)
            }
        } else {
            var season = Season()
            season.name = "Other episodes"
            season.number = 0
            season.description = "Other"
            season.id = "0"
            season.imageUrl = channel.image?.url
            season.show = show
            season.colorHex = "#0077ff"
            season.url = "${url}#season=1"
            season.uri = show.uri + ":season:0"
            var i = 0
            var seasonNumber = 0
            var currentSeason : String? = null;
            for (item in channel.articles) {
                if (item.getPubDate() != null) {
                    if (item.getSeasonPart() != currentSeason) {
                        currentSeason = item.getSeasonPart()
                        var seasonName = currentSeason
                        if (seasonName == "spring") {
                            seasonName = context.getString(R.string.the_spring)
                        }
                        if (seasonName == "autumn") {
                            seasonName = context.getString(R.string.the_autumn)
                        }
                        if (seasonName == "unknown") {
                            seasonName = context.getString(R.string.the_summer)
                        }
                        val year = item.getPubDate()!!.year + 1900
                        val seasonId = "${currentSeason}${year}"
                        season = Season()
                        season.name= "${seasonName} ${year}"
                        season.number = seasonNumber
                        season.description = "${currentSeason} ${year}"
                        season.id =  seasonId
                        season.imageUrl = channel.image?.url
                        season.show = show
                        season.colorHex = "#0077ff"
                        season.url = "${url}#season=" + seasonId
                        season.uri = show.uri + ":season:" + seasonId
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

                val episode = Episode()
                episode.number = i
                episode.id = item.guid!!
                episode.name = item.title!!
                episode.description = item.description!!
                episode.colorHex = item.colorHex!!
                episode.imageUrl = imageUrl2
                episode.season = season
                episode.url = "${url}#episode=" + item.guid
                episode.published = published
                /*episode.sponsor = null
                episode.eligibility = null
                episode.location = null
                episode.image = null*/
                episode.uri = show.uri + ":episode:" + Base64.getEncoder().encodeToString(item.guid!!.toByteArray())
                val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                if (sharedPref != null) {
                    val position = sharedPref.getLong(episode.uri + ":position", 0)
                    episode.position = position
                    val duration = sharedPref.getLong(episode.uri + ":duration", 0)
                    episode.duration = duration
                }
                for (_enclosure in item.enclosures) {
<<<<<<< HEAD
                    val enclosure = Enclosure(
                        id=_enclosure.url,
                        name = "",
                        contentType = _enclosure.contentType,
                        url = _enclosure.url,
                        license = null,
                        episode = episode
                    )
=======
                    val enclosure = Enclosure()
                    enclosure.name = ""
                    enclosure.contentType = _enclosure.contentType!!
                    enclosure.url = _enclosure.url
                    enclosure.license = null
                    enclosure.episode = episode
>>>>>>> 4f0a7d0c4cfa564ab1471e4ffe6ab47d2c765429
                    episode.enclosures.add(enclosure)
                }
                season.episodes.add(episode)
                show.episodes.add(episode)
                i += 1
            }
            show.seasons.add(season)
        }
        /*
        val gson = Gson()
        val jsonData = gson.toJson(show)

        with (sharedPref.edit()) {
            putString(show.uri, jsonData)
            apply()
        }

         */
        return show
    }
}