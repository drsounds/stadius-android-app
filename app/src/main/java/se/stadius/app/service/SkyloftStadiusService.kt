package se.stadius.app.service
import com.apollographql.apollo3.ApolloClient

import android.content.Context
import se.stadius.app.GetEpisodeByIdQuery
import se.stadius.app.GetShowByIdQuery
import se.stadius.app.fragment.*
import se.stadius.app.models.*
import java.util.*

fun createShowFromFragment(showNodeFragment: ShowNodeFragment) : Show {
    return Show(
        id=showNodeFragment.genericNodeFragment.id,
        name=showNodeFragment.genericNodeFragment.name,
        description = showNodeFragment.genericNodeFragment.description,
        imageUrl =  showNodeFragment.genericNodeFragment.imageUrl,
        color = showNodeFragment.genericNodeFragment.colorHex,
        url = "",
        uri = "skyloft:show:${showNodeFragment.id}",
        image = null,
        tokenUrl = null,
        termsOfUseUrl = null,
        received = Date(),
        publisher = null,
        privacyPolicyUrl = null,
        membershipUrl = null
    )
}

fun createSeasonFromFragment(seasonNodeFragment: SeasonNodeFragment) : Season {
    return Season(
        id=seasonNodeFragment.genericNodeFragment.id,
        name=seasonNodeFragment.genericNodeFragment.name!!,
        description = seasonNodeFragment.genericNodeFragment.description!!,
        imageUrl =  seasonNodeFragment.genericNodeFragment.imageUrl,
        color = seasonNodeFragment.genericNodeFragment.colorHex,
        url = "",
        uri = "skyloft:season:${seasonNodeFragment.genericNodeFragment.id}",
        show = createShowFromFragment(seasonNodeFragment.show!!.showNodeFragment),
        number = seasonNodeFragment.number
    )
}


fun createFullEpisodeFromFragment(fullEpisodeNodeFragment: FullEpisodeNodeFragment) : Episode {
    return Episode(
        id=fullEpisodeNodeFragment.genericNodeFragment.id,
        name=fullEpisodeNodeFragment.genericNodeFragment.name!!,
        description = fullEpisodeNodeFragment.genericNodeFragment.description!!,
        imageUrl =  fullEpisodeNodeFragment.genericNodeFragment.imageUrl,
        color = fullEpisodeNodeFragment.genericNodeFragment.colorHex,
        url = "",
        uri = "skyloft:season:${fullEpisodeNodeFragment.genericNodeFragment.id!!}",
        season = createSeasonFromFragment(
            fullEpisodeNodeFragment.season!!.seasonNodeFragment
        ),
        show = createShowFromFragment(

        )
    )
}

class SkyloftStadiusService(context: Context) : SuspendStadiusService() {

    val apolloClient = ApolloClient.Builder()
        .serverUrl("https://www.alexfors.se/graphql")
        .build()

    override suspend fun getHub(id: String): CanvasObject? {
        TODO("Not yet implemented")
    }

    override suspend fun login(username: String, password: String): User? {
        TODO("Not yet implemented")
    }

    override suspend fun getFavorites(q: String): MutableList<Favorite>? {
        TODO("Not yet implemented")
    }

    override suspend fun getShow(id: String, refresh: Boolean): Show? {
        val showNode = apolloClient.query(GetShowByIdQuery(id)).execute().data!!.show!!.fullShowNode
        var show = Show(
            id=showNode.id,
            name=showNode.name,
            description=showNode.description,
            imageUrl=showNode.imageUrl,
            color="#888888",  // TODO Fix colors
            uri="skyloft:show:${showNode.id}",
            image = null,
            membershipUrl = null,
            privacyPolicyUrl = null,
            publisher = null,
            received = Date(),
            termsOfUseUrl = null,
            tokenUrl = null,
            url = null
        )
        for (seasonNode in showNode.seasons!!) {
            val season = Season(
                number=seasonNode!!.number,
                id=seasonNode!!.id,
                name=seasonNode!!.name!!,
                description = seasonNode!!.description!!,
                imageUrl = seasonNode!!.imageUrl!!,
                url = "",
                uri = "",
                color = null,
                show = show
            )
            for (episodeNode in seasonNode.episodes!!) {
                val episode = Episode(
                    id=id,
                    name=episodeNode.name,
                    description=episodeNode.description,
                    number = episodeNode.number,
                    imageUrl = episodeNode.imageUrl,
                    image = null,
                    color = episodeNode.colorHex,
                    duration = 0,
                    position = 0,
                    published = episodeNode.published,
                    eligibility = null,
                    location = null,
                    season = season,
                    sponsor = null,
                    url = null,
                    uri = "skyloft:episode:${episodeNode.id}"
                )
                season.episodes.add(episode)
            }
            show.seasons.add(season)
        }
        return show
    }

    override suspend fun search(q: String, type: String?): Results<Node>? {
        TODO("Not yet implemented")
    }

    override suspend fun getEpisode(id: String, refresh: Boolean): Episode? {
        val episodeNode = apolloClient.query(GetEpisodeByIdQuery(id)).execute().data!!.episode
        val seasonNode = episodeNode!!.season

        val season = Season(
            id=seasonNode!!.id,
            name=seasonNode!!.name!!,
            description=seasonNode.description!!,
            imageUrl=null,
            url = null,
            color = null,
            number = seasonNode.number!!,
            show = Show(
                id=seasonNode.show!!.id,
                name=seasonNode.show!!.name,
                description=seasonNode.show!!.description,

            )
        )
        val episode = Episode(
            id=id,
            name=episodeNode!!.name,
            description=episodeNode!!.description,
            number = episodeNode!!.number,
            imageUrl = episodeNode!!.imageUrl,
            image = null,
            color = episodeNode!!.colorHex,
            duration = 0,
            position = 0,
            published = episodeNode!!.published,
            eligibility = null,
            location = null,
            season =
            sponsor = null,
            url = null,
            uri = "skyloft:episode:${episodeNode.id}"
        )

    }

    override suspend fun toggleCreateFavorite(uri: String): Favorite? {
        TODO("Not yet implemented")
    }

}