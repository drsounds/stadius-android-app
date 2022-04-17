package se.stadius.app.service
import com.apollographql.apollo3.ApolloClient

import android.content.Context
import se.stadius.app.GetEpisodeByIdQuery
import se.stadius.app.GetHubByIdQuery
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
        colorHex = showNodeFragment.genericNodeFragment.colorHex,
        url = "",
        uri = "skyloft:show:${showNodeFragment.genericNodeFragment.id}",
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
        colorHex = seasonNodeFragment.genericNodeFragment.colorHex,
        url = "",
        uri = "skyloft:season:${seasonNodeFragment.genericNodeFragment.id}",
        show = createShowFromFragment(seasonNodeFragment.show!!.showNodeFragment),
        number = seasonNodeFragment.number
    )
}

fun createEpisodeFromFragment(episodeNodeFragment: EpisodeNodeFragment) : Episode {
    val genericNodeFragment = episodeNodeFragment.genericNodeFragment
    return Episode(
        id=genericNodeFragment.id,
        name=genericNodeFragment.name!!,
        description = genericNodeFragment.description!!,
        imageUrl =  genericNodeFragment.imageUrl,
        colorHex = genericNodeFragment.colorHex,
        url = "",
        uri = "skyloft:season:${genericNodeFragment.id}",
        season = createSeasonFromFragment(
            episodeNodeFragment.season!!.seasonNodeFragment
        ),
        eligibility = null,
        sponsor = null,
        duration = 0,
        position = 0,
        published = null,
        location = null,
        image = null,
        number = 0
    )
}

fun createFullShowFromFragment(fullShowNodeFragment: FullShowNodeFragment) : Show {
    val show = createShowFromFragment(fullShowNodeFragment.showNodeFragment)
    for (seasonNode in fullShowNodeFragment.seasons!!) {
        val season = createFullSeasonFromFragment(seasonNode!!.fullSeasonNodeFragment)
        show.seasons.add(season)
        for (episodeNode in seasonNode.fullSeasonNodeFragment.episodes!!) {
            val episode = createEpisodeFromFragment(episodeNode!!.episodeNodeFragment)
            season.episodes.add(episode)
        }
    }
    return show
}


fun createFullSeasonFromFragment(fullSeasonNodeFragment: FullSeasonNodeFragment) : Season {
    val seasonNodeFragment = fullSeasonNodeFragment.seasonNodeFragment
    val season = Season(
        id=seasonNodeFragment.genericNodeFragment.id,
        name=seasonNodeFragment.genericNodeFragment.name!!,
        description = seasonNodeFragment.genericNodeFragment.description!!,
        imageUrl =  seasonNodeFragment.genericNodeFragment.imageUrl,
        colorHex = seasonNodeFragment.genericNodeFragment.colorHex,
        url = "",
        uri = "skyloft:season:${seasonNodeFragment.genericNodeFragment.id}",
        show = createShowFromFragment(seasonNodeFragment.show!!.showNodeFragment),
        number = seasonNodeFragment.number
    )
    for (episodeNode in fullSeasonNodeFragment.episodes!!) {
        val episode = createEpisodeFromFragment(episodeNode!!.episodeNodeFragment)
        season.episodes.add(episode)
    }
    return season
}


fun createFullEpisodeFromFragment(fullEpisodeNodeFragment: FullEpisodeNodeFragment) : Episode {
    return Episode(
        id=fullEpisodeNodeFragment.genericNodeFragment.id,
        name=fullEpisodeNodeFragment.genericNodeFragment.name!!,
        description = fullEpisodeNodeFragment.genericNodeFragment.description!!,
        imageUrl =  fullEpisodeNodeFragment.genericNodeFragment.imageUrl,
        colorHex = fullEpisodeNodeFragment.genericNodeFragment.colorHex,
        url = "",
        uri = "skyloft:season:${fullEpisodeNodeFragment.genericNodeFragment.id}",
        season = createSeasonFromFragment(
            fullEpisodeNodeFragment.season!!.seasonNodeFragment
        ),
        number = 0,
        image = null,
        location = null,
        eligibility = null,
        published = null,
        position = 0,
        duration = 0,
        sponsor = null
    )
}

fun createFullHubFromFragment(fullHubNodeFragment: FullHubNodeFragment) : Hub {
    val hub = createHubFromFragment(fullHubNodeFragment.hubNodeFragment)
    for (blockNode in fullHubNodeFragment.blocks!!) {
        val block = createBlockFromFragment(blockNode!!.blockNodeFragment)
        for (blockItemNode in blockNode.items!!) {
            val blockItem = createBlockItemFromFragment(blockItemNode!!.blockItemNodeFragment)
            block.objects.add(blockItem)
        }
        hub.objects.add(block)
    }
    return hub
}

fun createHubFromFragment(hubNodeFragment: HubNodeFragment) : Hub {
    val genericNodeFragment = hubNodeFragment.genericNodeFragment
    return Hub(
        name = genericNodeFragment.name,
        description = genericNodeFragment.description,
        subType = hubNodeFragment.type,
        uri = "skyloft:hub:${genericNodeFragment.id}",
        imageUrl = genericNodeFragment.imageUrl,
        colorScheme = null,
        colorHex = genericNodeFragment.colorHex,
        sponsor = null,
        type = "hub"
    )
}

fun createBlockFromFragment(blockNodeFragment: BlockNodeFragment) : CanvasObject {
    return CanvasObject(
        sponsor = null,
        color = null,
        colorScheme = null,
        imageUrl = blockNodeFragment.genericNodeFragment.imageUrl,
        description = blockNodeFragment.genericNodeFragment.description,
        uri = "",
        type = blockNodeFragment.type,
        name = blockNodeFragment.genericNodeFragment.name,
        objects = mutableListOf(),
        subType = blockNodeFragment.blockType
    )
}

fun createBlockItemFromFragment(blockItemNodeFragment: BlockItemNodeFragment) : CanvasObject {
    return CanvasObject(
        sponsor = null,
        color = null,
        colorScheme = null,
        imageUrl = blockItemNodeFragment.genericNodeFragment.imageUrl,
        description = blockItemNodeFragment.genericNodeFragment.description,
        uri = "",
        type = blockItemNodeFragment.type,
        name = blockItemNodeFragment.genericNodeFragment.name,
        objects = mutableListOf(),
        subType = blockItemNodeFragment.itemType
    )
}

class SkyloftStadiusService(context: Context) : SuspendStadiusService() {

    private val apolloClient = ApolloClient.Builder()
        .serverUrl("https://www.alexfors.se/graphql")
        .build()

    override suspend fun getHub(id: String): Hub? {
        val hubNode = apolloClient.query(GetHubByIdQuery(id)).execute().data!!
        return createFullHubFromFragment(hubNode.hub!!.fullHubNodeFragment)
    }

    override suspend fun login(username: String, password: String): User? {
        TODO("Not yet implemented")
    }

    override suspend fun getFavorites(q: String): MutableList<Favorite>? {
        return mutableListOf()
    }

    override suspend fun getShow(id: String, refresh: Boolean): Show {
        val showNode = apolloClient.query(GetShowByIdQuery(id)).execute().data!!.show!!
        return createFullShowFromFragment(showNode.fullShowNodeFragment)
    }

    override suspend fun search(q: String, type: String?): Results<Node>? {
        TODO("Not yet implemented")
    }

    override suspend fun getEpisode(id: String, refresh: Boolean): Episode? {
        val episodeNode = apolloClient.query(GetEpisodeByIdQuery(id)).execute().data!!.episode
        return createFullEpisodeFromFragment(episodeNode!!.fullEpisodeNodeFragment)
    }

    override suspend fun toggleCreateFavorite(uri: String): Favorite? {
        TODO("Not yet implemented")
    }

}