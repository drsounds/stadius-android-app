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
    val show = Show()
    show.id=showNodeFragment.genericNodeFragment.id
    show.name=showNodeFragment.genericNodeFragment.name!!
    show.description = showNodeFragment.genericNodeFragment.description!!
    show.imageUrl =  showNodeFragment.genericNodeFragment.imageUrl
    show.colorHex = showNodeFragment.genericNodeFragment.colorHex!!
    show.url = ""
    show.uri = "skyloft:show:${showNodeFragment.genericNodeFragment.id}"
    show.publisher = publisher
    return show
}

fun createSeasonFromFragment(seasonNodeFragment: SeasonNodeFragment) : Season {
    val season = Season()
    season.id=seasonNodeFragment.genericNodeFragment.id
    season.name=seasonNodeFragment.genericNodeFragment.name!!
    season.description = seasonNodeFragment.genericNodeFragment.description!!
    season.imageUrl =  seasonNodeFragment.genericNodeFragment.imageUrl!!
    season.colorHex = seasonNodeFragment.genericNodeFragment.colorHex!!
    season.url = ""
    season.uri = "skyloft:season:${seasonNodeFragment.genericNodeFragment.id}"
    season.show = createShowFromFragment(seasonNodeFragment.show!!.showNodeFragment)
    season.number = seasonNodeFragment.number
    return season
}

fun createFullEpisodeFromFragment(fullEpisodeNodeFragment: FullEpisodeNodeFragment) : Episode {
    val episode = createEpisodeFromFragment(fullEpisodeNodeFragment.episodeNodeFragment)
    episode.season = createSeasonFromFragment(fullEpisodeNodeFragment.season!!.seasonNodeFragment)
    for (seasonNode in fullEpisodeNodeFragment.season.show!!.seasons!!) {
        val season = createSeasonFromFragment(seasonNode!!.seasonNodeFragment)
        episode.season!!.show!!.seasons.add(season)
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
    val season = Season()
    season.id=seasonNodeFragment.genericNodeFragment.id
    season.name=seasonNodeFragment.genericNodeFragment.name!!
    season.description = seasonNodeFragment.genericNodeFragment.description!!
    season.imageUrl =  seasonNodeFragment.genericNodeFragment.imageUrl
    season.colorHex = seasonNodeFragment.genericNodeFragment.colorHex!!
    season.url = ""
    season.uri = "skyloft:season:${seasonNodeFragment.genericNodeFragment.id}"
    season.show = createShowFromFragment(seasonNodeFragment.show!!.showNodeFragment)
    season.number = seasonNodeFragment.number

    for (episodeNode in fullSeasonNodeFragment.episodes!!) {
        val episode = createEpisodeFromFragment(episodeNode!!.episodeNodeFragment)
        season.episodes.add(episode)
    }
    return season
}

fun createEnclosureFromFragment(enclosureNodeFragment: EnclosureNodeFragment) : Enclosure {
<<<<<<< HEAD
    return Enclosure(
        name="",
        id=enclosureNodeFragment.id,
        contentType = enclosureNodeFragment.contentType,
        url=enclosureNodeFragment.url,
        episode = null,
        license = null
    )
=======
    val enclosure = Enclosure()
    enclosure.name=""
    enclosure.contentType = enclosureNodeFragment.contentType
    enclosure.url=enclosureNodeFragment.url
    enclosure.episode = null
    enclosure.license = null
    return enclosure
>>>>>>> 4f0a7d0c4cfa564ab1471e4ffe6ab47d2c765429
}
fun createSegmentFromFragment(segmentNodeFragment: SegmentNodeFragment) : Segment {
    val genericNodeFragment = segmentNodeFragment.genericNodeFragment
    val segment = Segment()
    segment.name=genericNodeFragment.name!!
    segment.position = segmentNodeFragment.position.toLong()
    segment.imageUrl = genericNodeFragment.imageUrl!!
    segment.description = genericNodeFragment.description!!
    segment.duration = segmentNodeFragment.duration.toLong()
    segment.canvasObject = null
    segment.colorHex = genericNodeFragment.colorHex!!
    segment.enclosure = null
    segment.id = genericNodeFragment.id
    segment.isVisual = false
    segment.segmentType = "segment"
    return segment
}
fun createEpisodeFromFragment(episodeNodeFragment: EpisodeNodeFragment) : Episode {
    val genericNodeFragment = episodeNodeFragment.genericNodeFragment
<<<<<<< HEAD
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
        sponsor = null
=======
    val episode = Episode()
    episode.id=genericNodeFragment.id
    episode.name=genericNodeFragment.name!!
    episode.description = genericNodeFragment.description!!
    episode.imageUrl =  genericNodeFragment.imageUrl
    episode.colorHex =genericNodeFragment.colorHex!!
    episode.url = ""
    episode.uri = "skyloft:season:${genericNodeFragment.id}"
    episode.season = createSeasonFromFragment(
        episodeNodeFragment.season!!.seasonNodeFragment
>>>>>>> 4f0a7d0c4cfa564ab1471e4ffe6ab47d2c765429
    )
    episode.number = 0
    episode.published = null
    episode.position = episodeNodeFragment.duration.toLong()
    episode.duration = 0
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
    val hub = Hub()
    hub.name = genericNodeFragment.name!!
    hub.description = genericNodeFragment.description!!
    hub.subType = hubNodeFragment.type!!
    hub.uri = "skyloft:hub:${genericNodeFragment.id}"
    hub.imageUrl = genericNodeFragment.imageUrl
    hub.colorHex = genericNodeFragment.colorHex!!
    hub.sponsor = null
    hub.type = "hub"
    return hub
}

fun createBlockFromFragment(blockNodeFragment: BlockNodeFragment) : CanvasObject {
    val genericNodeFragment = blockNodeFragment.genericNodeFragment
    val canvasObject = CanvasObject()
    canvasObject.sponsor = null
    canvasObject.colorHex = genericNodeFragment.colorHex!!
    canvasObject.imageUrl = blockNodeFragment.genericNodeFragment.imageUrl!!
    canvasObject.description = blockNodeFragment.genericNodeFragment.description!!
    canvasObject.uri = "skyloft:block:${blockNodeFragment.genericNodeFragment.id}"
    canvasObject.type = blockNodeFragment.blockType!!
    canvasObject.name = genericNodeFragment.name!!
    canvasObject.objects = mutableListOf()
    canvasObject.subType = ""
    return canvasObject
}

fun createBlockItemFromFragment(blockItemNodeFragment: BlockItemNodeFragment) : CanvasObject {
    val canvasObject = CanvasObject()
    canvasObject.imageUrl = blockItemNodeFragment.genericNodeFragment.imageUrl!!
    canvasObject.description = blockItemNodeFragment.genericNodeFragment.description!!
    canvasObject.uri = blockItemNodeFragment.uri!!
    canvasObject.type = blockItemNodeFragment.itemType!!
    canvasObject.name = blockItemNodeFragment.genericNodeFragment.name!!
    canvasObject.objects = mutableListOf()
    canvasObject.subType = blockItemNodeFragment.itemType
    return canvasObject
}

fun createPublisherFromFragment(publisherNodeFragment: PublisherNodeFragment) : Publisher {
    val genericNodeFragment = publisherNodeFragment.genericNodeFragment
    val publisher = Publisher()
    publisher.id=genericNodeFragment.id
    publisher.name=genericNodeFragment.name!!
    publisher.privacyPolicyUrl = null
    publisher.termsOfUseUrl = null
    publisher.url = null
    publisher.email = null
    return publisher
}

fun createSearchResultFromFragment(searchNodeFragment: SearchNodeFragment) : SearchResult {
    val searchResult = SearchResult()
    searchResult.q = searchNodeFragment.q!!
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

fun createFollowerFromNodeFragment(followerNodeFragment: FollowerNodeFragment) : Follower {
    val follower = Follower()
    val containerNodeFragment = followerNodeFragment.containerNodeFragment
    follower.node = createNodeFromFragment(containerNodeFragment.node!!.genericNodeFragment)
    follower.id = containerNodeFragment.id
    return follower
}

fun createNodeFromFragment(nodeFragment: GenericNodeFragment) : Node {
    var node = Node()
    node.id = nodeFragment.id
    node.name = nodeFragment.name!!
    node.description = nodeFragment.description!!
    node.type = "node"
    return node
}

fun createFavoriteFromFragment(favoriteNodeFragment: FavoriteNodeFragment) : Favorite {
    val favorite = Favorite()
    favorite.id = favoriteNodeFragment.containerNodeFragment.id
    favorite.node = createNodeFromFragment(favoriteNodeFragment.containerNodeFragment.node!!.genericNodeFragment)
    return favorite
}

fun createUserFromFragment(userNodeFragment: UserNodeFragment) : User {
    return User(
        id=userNodeFragment.id,
        username=userNodeFragment.username,
        imageUrl = ""
    )
}

fun createPlaylistEntryFromFragment(playlistEntryNodeFragment: PlaylistEntryNodeFragment) : PlaylistEntry {
    val playlistEntry = PlaylistEntry()
    playlistEntry.id = playlistEntryNodeFragment.containerNodeFragment.id
    playlistEntry.node = createNodeFromFragment(playlistEntryNodeFragment.containerNodeFragment.node!!.genericNodeFragment)
    return playlistEntry
}

fun createSpiritFromFragment(spiritNodeFragment: SpiritNodeFragment) : Spirit {
    val spirit = Spirit()
    spirit.id = spiritNodeFragment.id
    return spirit
}

class SkyloftStadiusService(val context: Context) : SuspendStadiusService() {
    private val apolloClient : ApolloClient

    init {
        val accessToken = getSavedJSONWebToken(context)
        val logging = HttpLoggingInterceptor()
        logging.level = (HttpLoggingInterceptor.Level.BODY)
        val okHttpClient = OkHttpClient.Builder()
            /*.addNetworkInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader(
                        "Authorization",
                        "jwt ${accessToken}"
                    ).build()

                chain.proceed(request)
            }*/
            .addInterceptor(logging)
            .build()
        apolloClient = ApolloClient
            .Builder()
            .serverUrl("https://graph.alexfors.se/graphql/")
            .okHttpClient(okHttpClient)
            .addCustomScalarAdapter(DateTime.type, DateAdapter())
            .build()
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
            null
        }
    }

    override suspend fun getEnclosure(id: String): Enclosure? {
        val enclosureNode = apolloClient.query(GetEnclosureByIdQuery(id)).execute().data!!
        Log.v("enclosureId", id)
        return createEnclosureFromFragment(enclosureNode.enclosure!!.enclosureNodeFragment)
    }

    override suspend fun getFavorites(q: String): MutableList<Favorite>? {
        return try {
            val spiritNode = apolloClient.query(GetSpiritualFavoritesQuery(getSavedSpiritId(context)!!)).execute().data!!
            val favorites : MutableList<Favorite> = mutableListOf()
            for (favorite in spiritNode.spirit!!.favorites!!) {
                favorites.add(createFavoriteFromFragment(favorite!!.favoriteNodeFragment))
            }
            return favorites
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

    override suspend fun search(q: String, type: String?): SearchResult? {
        return try {
            val searchResultNode = apolloClient.query(SearchQuery(q)).execute().data!!
            createSearchResultFromFragment(searchResultNode.search!!.searchNodeFragment)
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

    override suspend fun addToFavorites(uri: String): Favorite? {
        return try {
            val spiritId = getSavedSpiritId(context) ?: return null

            val favoriteNode =
                apolloClient.mutation(AddToFavoritesMutation(uri, spiritId)).execute().data!!
            return createFavoriteFromFragment(favoriteNode.addNodeToFavorites!!.favorite!!.favoriteNodeFragment)
        } catch (e : Exception) {
            null
        }
    }

    override suspend fun addNodeToPlaylist(uri: String, position: Int, playlistId: String, spiritId: String) : PlaylistEntry? {
        return try {
            val playlistEntryNode = apolloClient.mutation(AddToPlaylistMutation( position,uri, playlistId, spiritId)).execute().data!!
            return createPlaylistEntryFromFragment(playlistEntryNode.addNodeToPlaylist!!.playlistEntry!!.playlistEntryNodeFragment)
        } catch (e : Exception) {
            null
        }
    }

    override suspend fun removeNodeFromPlaylist(id: String, spiritId: String) : PlaylistEntry? {
        return try {
            val playlistEntryNode = apolloClient.mutation(RemoveFromPlaylistMutation(id, spiritId)).execute().data!!
            return createPlaylistEntryFromFragment(playlistEntryNode.removeNodeFromPlaylist!!.playlistEntry!!.playlistEntryNodeFragment)
        } catch (e : Exception) {
            null
        }
    }
    override suspend fun removeFromFavorites(uri: String): Favorite? {
        TODO("Not yet implemented")
    }

    override suspend fun follow(uri: String): Follower? {
        return try {
            val followerNode =
                apolloClient.mutation(FollowMutation(uri, getSavedSpiritId(context)!!))
                    .execute().data!!
            return createFollowerFromNodeFragment(followerNode.followNode!!.follower!!.followerNodeFragment)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun unfollow(uri: String): Follower? {
        return try {
            val followerNode =
                apolloClient.mutation(UnfollowMutation(uri, getSavedSpiritId(context)!!))
                    .execute().data!!
            return createFollowerFromNodeFragment(followerNode.unfollowNode!!.follower!!.followerNodeFragment)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getPublisherById(id: String): Publisher? {
        TODO("Not yet implemented")
    }

    override suspend fun spiritualLogin(): Spirit? {
        val spiritualNode = apolloClient.mutation(CreateSpiritMutation("fes")).execute().data!!
        val spirit = createSpiritFromFragment(spiritualNode.generateSpirit!!.spirit!!.spiritNodeFragment)
        saveSpiritId(spirit.id, context)
        return spirit
    }

}