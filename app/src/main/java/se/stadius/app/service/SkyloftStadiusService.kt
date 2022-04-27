package se.stadius.app.service
import com.apollographql.apollo3.ApolloClient

import android.content.Context
import android.util.Log
import com.apollographql.apollo3.network.okHttpClient
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import se.stadius.app.*
import se.stadius.app.fragment.*
import se.stadius.app.models.*
import se.stadius.app.type.DateTime
import java.util.*

fun createShowFromFragment(showNodeFragment: ShowNodeFragment) : Show {
    var publisher : Publisher? = null
    if (showNodeFragment.publisher != null) {
        publisher = createPublisherFromFragment(showNodeFragment.publisher.publisherNodeFragment)
    }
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
        publisher = publisher,
        privacyPolicyUrl = null,
        membershipUrl = null,
        isFollowing = showNodeFragment.isFollowing!!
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
    episode.season = createSeasonFromFragment(fullEpisodeNodeFragment.season!!.seasonNodeFragment)
    for (seasonNode in fullEpisodeNodeFragment.season.show!!.seasons!!) {
        val season = createSeasonFromFragment(seasonNode!!.seasonNodeFragment)
        episode.season!!.show.seasons.add(season)
    }
    return episode
}

fun createFullShowFromFragment(fullShowNodeFragment: FullShowNodeFragment) : Show {
    val show = createShowFromFragment(fullShowNodeFragment.showNodeFragment)
    for (seasonNode in fullShowNodeFragment.seasons!!) {
        val season = createSeasonFromFragment(seasonNode!!.seasonNodeFragment)
        show.seasons.add(season)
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
        id=enclosureNodeFragment.id,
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
        uri = "skyloft:episode:${genericNodeFragment.id}",
        season = createSeasonFromFragment(
            episodeNodeFragment.season!!.seasonNodeFragment
        ),
        number = 0,
        image = null,
        location = null,
        eligibility = null,
        published = episodeNodeFragment.published,
        position = 0,
        duration = episodeNodeFragment.duration!!.toLong(),
        sponsor = null,
        isFavorite = episodeNodeFragment.isFavorite!!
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
    for (publisherNode in searchNodeFragment.publishers!!) {
        val publisher = createPublisherFromFragment(publisherNode!!.publisherNodeFragment)
        searchResult.publishers.add(publisher)
    }
    return searchResult
}

fun createNodeFromFragment(genericNodeFragment: GenericNodeFragment) : Node {
    return Node(
        id=genericNodeFragment.id,
        name = genericNodeFragment.name,
        description = genericNodeFragment.description,
        imageUrl = genericNodeFragment.imageUrl,
        type = genericNodeFragment.type,
        showId = null,
        seasonId = null,
        parentId = null,
        episodeId = null,
        number = 0,
        position = 0,
        duration = 0,
        uri = "skyloft:${genericNodeFragment.type}:${genericNodeFragment.id}"
    )
}

fun createFollowerFromFragment(followerNodeFragment: FollowerNodeFragment) : Follower {
    return Follower(
        id = followerNodeFragment.id,
        deleted = followerNodeFragment.deleted,
        node = createNodeFromFragment(followerNodeFragment.node!!.genericNodeFragment)
    )
}

fun createFavoriteFromFragment(favoriteNodeFragment: FavoriteNodeFragment) : Favorite {
    return Favorite(
        id = favoriteNodeFragment.id,
        deleted = favoriteNodeFragment.deleted,
        node = createNodeFromFragment(favoriteNodeFragment.node!!.genericNodeFragment!!)
    )
}


fun getSavedJSONWebToken(context: Context): String? {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)
    return prefs.getString("jwt", null)
}
fun saveJSONWebToken(value : String, context : Context) {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)
    with (prefs.edit()) {
        putString("jwt", value)
        apply()
    }
}

fun createUserFromFragment(userNodeFragment: UserNodeFragment) : User {
    return User(
        id=userNodeFragment.id,
        username=userNodeFragment.username,
        imageUrl = ""
    )
}

class SkyloftStadiusService(val context: Context) : SuspendStadiusService() {
    val apolloClient : ApolloClient

    init {
        val accessToken = getSavedJSONWebToken(context)
        val logging = HttpLoggingInterceptor()
        logging.level = (HttpLoggingInterceptor.Level.BODY)
        val okHttpClient = OkHttpClient.Builder()
            .addNetworkInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader(
                        "Authorization",
                        "jwt ${accessToken}"
                    ).build()

                chain.proceed(request)
            }
            .addInterceptor(logging)
            .build()
        apolloClient = ApolloClient
            .Builder()
            .serverUrl("https://graph.alexfors.se/graphql/")
            .okHttpClient(okHttpClient)
            .addCustomScalarAdapter(DateTime.type, DateAdapter())
            .build()
    }

    override suspend fun getPlaylist(id: String): Playlist? {
        return try {
            val playlistNode = apolloClient.query(GetPlaylistByIdQuery(id)).execute().data!!
            createFullPlaylistFromFragment(playlistNode.hub!!.fullHubNodeFragment)
        } catch (e : Exception) {
            return null
        }
    }


    override suspend fun getHub(id: String): Hub? {
        return try {
            val hubNode = apolloClient.query(GetHubByIdQuery(id)).execute().data!!
            createFullHubFromFragment(hubNode.hub!!.fullHubNodeFragment)
        } catch (e : Exception) {
            return null
        }
    }

    override suspend fun logout() {
        TODO("Not yet implemented")
    }

    override suspend fun toggleFollowNode(uri: String) : Follower? {
        val followerNode = apolloClient.mutation(ToggleFollowNodeMutation(uri)).execute().data!!.toggleFollowNode
        return createFollowerFromFragment(followerNode!!.follower!!.followerNodeFragment)
    }

    override suspend fun toggleFavoriteNode(uri: String) : Favorite? {
        val favoriteNode = apolloClient.mutation(ToggleFavoriteNodeMutation(uri)).execute().data!!.toggleFavoriteNode
        return createFavoriteFromFragment(favoriteNode!!.favorite!!.favoriteNodeFragment)
    }

    override suspend fun getMe(): User? {
        val userNode = apolloClient.query(GetMeQuery()).execute().data!!.me
        return createUserFromFragment(userNode!!.userNodeFragment)
    }

    override suspend fun getSeasonById(id: String): Season? {
        val seasonNode = apolloClient.query(GetSeasonByIdQuery(id)).execute().data!!.season
        return createFullSeasonFromFragment(seasonNode!!.fullSeasonNodeFragment)
    }

    override suspend fun login(username: String, password: String): User? {
        return try {
            val loginResult = apolloClient.mutation(LoginMutation(username, password)).execute().data!!
            val token = loginResult.tokenAuth!!.token
            saveJSONWebToken(token, context)
            return this.getMe()
        } catch (e :Exception) {
            throw e
        }
    }



    override suspend fun getEnclosure(id: String): Enclosure? {
        val enclosureNode = apolloClient.query(GetEnclosureByIdQuery(id)).execute().data!!
        Log.v("enclosureId", id)
        return createEnclosureFromFragment(enclosureNode.enclosure!!.enclosureNodeFragment)
    }

    override suspend fun getFavoriteEpisodes(q: String): MutableList<Favorite>? {
        return try {
            val libraryNode = apolloClient.query(GetFavoriteEpisodesQuery()).execute().data!!
            val favorites : MutableList<Favorite> = mutableListOf()
            for (favoriteNode in libraryNode.me!!.episodes!!) {
                val favorite = createFavoriteFromFragment(favoriteNode!!.favoriteNodeFragment!!)
                favorites.add(favorite)
            }
            favorites
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createSegmentFromPosition(episodeId: String, name: String, pos: Long, duration: Long) : Segment? {
        return try {
            val createSegmentResult = apolloClient.mutation(CreateSegmentMutation(episodeId, pos.toInt(), duration.toInt(), name)).execute().data!!
            val segment = createSegmentFromFragment(createSegmentResult.createSegment!!.segment!!.segmentNodeFragment)
            segment
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getFollowingShows(q: String): MutableList<Follower>? {
        return try {
            val libraryNode = apolloClient.query(GetFollowingShowsQuery()).execute().data!!
            val shows : MutableList<Follower> = mutableListOf()
            for (showNode in libraryNode.me!!.shows!!) {
                val follower = createFollowerFromFragment(showNode!!.followerNodeFragment)
                shows.add(follower)
            }
            shows
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getShow(id: String, refresh: Boolean): Show? {
        return try {
            val showNode = apolloClient.query(GetShowByIdQuery(id)).execute().data!!.show!!
            return createFullShowFromFragment(showNode.fullShowNodeFragment)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getCurrentUser(): User? {
        return try {
            val token = getSavedJSONWebToken(context)

            if (token != null) {
                val userNode = apolloClient.query(GetMeQuery()).execute().data!!
                createUserFromFragment(userNode.me!!.userNodeFragment)
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun search(q: String, type: String?): SearchResult? {
        return try {
            val searchResultNode = apolloClient.query(SearchQuery(q)).execute().data!!
            return createSearchResultFromFragment(searchResultNode.search!!.searchNodeFragment)
        } catch (e: Exception) {
            throw e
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