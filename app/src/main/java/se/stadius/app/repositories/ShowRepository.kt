package se.stadius.app.repositories

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.ImageBitmap
import androidx.preference.PreferenceManager
import com.google.gson.Gson
import com.prof.rssparser.Parser
import se.stadius.app.R
import se.stadius.app.db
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
        val guid = channel.guid
        val image : ImageBitmap? = null
        var uri =  "stadius:show:" + Base64.getEncoder().encodeToString(url.toByteArray())
        if (guid != null) {
            uri ="stadius:show:" + Base64.getEncoder().encodeToString(guid.toByteArray())
        }
        val show = Show(
            name = channel.title,
            description = channel.description,
            imageUrl = imageUrl,
            color = channel.color,
            url = url,
            uri = uri,
            membershipUrl = "",
            tokenUrl = "",
            privacyPolicyUrl = "",
            termsOfUseUrl = "",
            image = image,
            publisher = null,
            received = Date()
        )
        if (db != null) {
            var savedObject = db!!.favoriteDao().getSavedObjectByUri(show.uri!!)
            if (savedObject == null) {
                savedObject = show.toSavedObject()
                db!!.favoriteDao().insertAll(savedObject)
            }
        }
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
                val season = Season(
                    name = _season.name!!,
                    number = _season.number,
                    description = "",
                    id = _season.number.toString(),
                    imageUrl = channel.image?.url,
                    show = show,
                    color = _season.color,
                    url = "${url}#season=1",
                    uri = show.uri + ":season:" + _season.number.toString()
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
                        image = null,
                        uri = show.uri + ":episode:" + Base64.getEncoder().encodeToString(item.guid!!.toByteArray())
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
                url = "${url}#season=1",
                uri = show.uri + ":season:0"
            )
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
                        season = Season(
                            name = "${seasonName} ${year}",
                            number = seasonNumber,
                            description = "${currentSeason} ${year}",
                            id =  seasonId,
                            imageUrl = channel.image?.url,
                            show = show,
                            color = "#0077ff",
                            url = "${url}#season=" + seasonId,
                            uri = show.uri + ":season:" + seasonId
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
                    image = null,
                    uri = show.uri + ":episode:" + Base64.getEncoder().encodeToString(item.guid!!.toByteArray())

                )
                if (db != null) {
                    var savedObject = db!!.favoriteDao().getSavedObjectByUri(episode.uri!!)
                    if (savedObject == null) {
                        savedObject = episode.toSavedObject()
                        db!!.favoriteDao().insertAll(savedObject)
                    }
                }
                val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                if (sharedPref != null) {
                    val position = sharedPref.getLong(episode.uri + ":position", 0)
                    episode.position = position
                    val duration = sharedPref.getLong(episode.uri + ":duration", 0)
                    episode.duration = duration
                }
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