package se.stadius.app.service
import com.apollographql.apollo3.ApolloClient

import android.content.Context
import se.stadius.app.GetEpisodeByIdQuery
import se.stadius.app.GetHubByIdQuery
import se.stadius.app.GetShowByIdQuery
import se.stadius.app.SearchQuery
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
        publisher = createPublisherFromFragment(showNodeFragment.publisher!!.publisherNodeFragment),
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

fun createFullEpisodeFromFragment(fullEpisodeNodeFragment: FullEpisodeNodeFragment) : Episode {
    val episode = createEpisodeFromFragment(fullEpisodeNodeFragment.episodeNodeFragment)
    episode.season = createFullSeasonFromFragment(fullEpisodeNodeFragment.season!!.fullSeasonNodeFragment)
    for (seasonNode in fullEpisodeNodeFragment.season.fullSeasonNodeFragment.show!!.seasons!!) {
        val season = createSeasonFromFragment(seasonNode!!.seasonNodeFragment)
        for (episodeNode in seasonNode.episodes!!) {
            val relatedEpisode = createEpisodeFromFragment(episodeNode!!.episodeNodeFragment)
            season.episodes.add(relatedEpisode)
        }
        episode.season!!.show.seasons.add(season)
    }
    return episode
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

fun createEnclosureFromFragment(enclosureNodeFragment: EnclosureNodeFragment) : Enclosure {
    return Enclosure(
        name="",
        contentType = enclosureNodeFragment.contentType,
        url=enclosureNodeFragment.url,
        episode = null,
        license = null
    )
}
fun createSegmentFromFragment(segmentNodeFragment: SegmentNodeFragment) : Segment {
    val genericNodeFragment = segmentNodeFragment.genericNodeFragment
    return Segment(
        name=genericNodeFragment.name!!,
        position = segmentNodeFragment.position.toLong(),
        imageUrl = genericNodeFragment.imageUrl,
        description = genericNodeFragment.description,
        duration = segmentNodeFragment.duration.toLong(),
        canvasObject = null,
        colorHex = genericNodeFragment.colorHex,
        enclosure = null,
        enclosure_id = null,
        episode = null,
        episode_id = null,
        id = genericNodeFragment.id,
        isVisual = false,
        segmentType = "segment"
    )
}
fun createEpisodeFromFragment(episodeNodeFragment: EpisodeNodeFragment) : Episode {
    val genericNodeFragment = episodeNodeFragment.genericNodeFragment
    val episode = Episode(
        id=genericNodeFragment.id,
        name=genericNodeFragment.name!!,
        description = genericNodeFragment.description!!,
        imageUrl =  genericNodeFragment.imageUrl,
        colorHex =genericNodeFragment.colorHex,
        url = "",
        uri = "skyloft:season:${genericNodeFragment.id}",
        season = createSeasonFromFragment(
            episodeNodeFragment.season!!.seasonNodeFragment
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
    if (episodeNodeFragment.enclosure != null) {
        val enclosure = createEnclosureFromFragment(episodeNodeFragment.enclosure.enclosureNodeFragment)
        enclosure.episode = episode
        episode.enclosures.add(
            enclosure
        )
    }
    if (episodeNodeFragment.segments != null) {
        for (segmentNode in episodeNodeFragment.segments) {
            episode.segments.add(
                createSegmentFromFragment(segmentNode!!.segmentNodeFragment)
            )
        }
    }
    return episode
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
        uri = "skyloft:block:${blockNodeFragment.genericNodeFragment.id}",
        type = blockNodeFragment.blockType,
        name = blockNodeFragment.genericNodeFragment.name,
        objects = mutableListOf(),
        subType = ""
    )
}

fun createBlockItemFromFragment(blockItemNodeFragment: BlockItemNodeFragment) : CanvasObject {
    return CanvasObject(
        sponsor = null,
        color = null,
        colorScheme = null,
        imageUrl = blockItemNodeFragment.genericNodeFragment.imageUrl,
        description = blockItemNodeFragment.genericNodeFragment.description,
        uri = blockItemNodeFragment.uri,
        type = blockItemNodeFragment.itemType,
        name = blockItemNodeFragment.genericNodeFragment.name,
        objects = mutableListOf(),
        subType = blockItemNodeFragment.itemType
    )
}

fun createPublisherFromFragment(publisherNodeFragment: PublisherNodeFragment) : Publisher {
    val genericNodeFragment = publisherNodeFragment.genericNodeFragment
    return Publisher(
        id=genericNodeFragment.id,
        name=genericNodeFragment.name,
        privacyPolicyUrl = null,
        termsOfUseUrl = null,
        url = null,
        email = null
    )
}

fun createSearchResultFromFragment(searchNodeFragment: SearchNodeFragment) : SearchResult {
    val searchResult = SearchResult(
        q=searchNodeFragment.q
    )
    for (showNode in searchNodeFragment.shows!!) {
        val show = createShowFromFragment(showNode!!.showNodeFragment)
        searchResult.shows.add(show)
    }
    for (episodeNode in searchNodeFragment.episodes!!) {
        val episode = createEpisodeFromFragment(episodeNode!!.episodeNodeFragment)
        searchResult.episodes.add(episode)
    }
    return searchResult
}

class SkyloftStadiusService(context: Context) : SuspendStadiusService() {

    private val apolloClient = ApolloClient.Builder()
        .serverUrl("https://graph.alexfors.se/graphql/")
        .build()

    override suspend fun getHub(id: String): Hub? {
        return try {
            val hubNode = apolloClient.query(GetHubByIdQuery(id)).execute().data!!
            createFullHubFromFragment(hubNode.hub!!.fullHubNodeFragment)
        } catch (e : Exception) {
            return null
        }
    }

    override suspend fun login(username: String, password: String): User? {
        TODO("Not yet implemented")
    }

    override suspend fun getFavorites(q: String): MutableList<Favorite>? {
        return mutableListOf()
    }

    override suspend fun getShow(id: String, refresh: Boolean): Show? {
        return try {
            val showNode = apolloClient.query(GetShowByIdQuery(id)).execute().data!!.show!!
            return createFullShowFromFragment(showNode.fullShowNodeFragment)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun search(q: String, type: String?): SearchResult? {
        return try {
            val searchResultNode = apolloClient.query(SearchQuery(q)).execute().data!!
            return createSearchResultFromFragment(searchResultNode.search!!.searchNodeFragment)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getEpisode(id: String, refresh: Boolean): Episode? {
        return try {
            val episodeNode = apolloClient.query(GetEpisodeByIdQuery(id)).execute().data!!.episode
            return createFullEpisodeFromFragment(episodeNode!!.fullEpisodeNodeFragment)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun toggleCreateFavorite(uri: String): Favorite? {
        TODO("Not yet implemented")
    }

    override suspend fun getPublisherById(id: String): Publisher? {
        TODO("Not yet implemented")
    }

}