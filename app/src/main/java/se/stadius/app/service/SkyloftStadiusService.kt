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
import se.stadius.app.type.BookNode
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
    show.type = "show"
    show.description = showNodeFragment.genericNodeFragment.description
    show.imageUrl =  showNodeFragment.genericNodeFragment.imageUrl
    show.colorHex = showNodeFragment.genericNodeFragment.colorHex
    show.url = ""
    show.uri = "skyloft:show:${showNodeFragment.genericNodeFragment.id}"
    show.publisher = publisher
    return show
}

fun createSeasonFromFragment(seasonNodeFragment: SeasonNodeFragment) : Season {
    val season = Season()
    season.id=seasonNodeFragment.genericNodeFragment.id
    season.name=seasonNodeFragment.genericNodeFragment.name!!
    season.type = "season"
    season.description = seasonNodeFragment.genericNodeFragment.description
    season.imageUrl =  seasonNodeFragment.genericNodeFragment.imageUrl
    season.colorHex = seasonNodeFragment.genericNodeFragment.colorHex
    season.url = ""
    season.uri = "skyloft:season:${seasonNodeFragment.genericNodeFragment.id}"
    season.show = createShowFromFragment(seasonNodeFragment.show!!.showNodeFragment)
    season.number = seasonNodeFragment.number
    return season
}

fun createFullEpisodeFromFragment(fullEpisodeNodeFragment: FullEpisodeNodeFragment) : Episode {
    val episode = createEpisodeFromFragment(fullEpisodeNodeFragment.episodeNodeFragment)
    if (fullEpisodeNodeFragment.visual != null) {
        episode.visual =
            createEnclosureFromFragment(fullEpisodeNodeFragment.visual!!.enclosureNodeFragment)
    }
    if (fullEpisodeNodeFragment.enclosure != null) {
        episode.enclosure =
            createEnclosureFromFragment(fullEpisodeNodeFragment.enclosure!!.enclosureNodeFragment)
    }
    if (fullEpisodeNodeFragment.season != null) {
        episode.season = createSeasonFromFragment(fullEpisodeNodeFragment.season!!.seasonNodeFragment)
        if (fullEpisodeNodeFragment.season!!.show != null) {
            for (seasonNode in fullEpisodeNodeFragment.season.show!!.seasons!!) {
                val season = createSeasonFromFragment(seasonNode!!.seasonNodeFragment)
                episode.season!!.show!!.seasons.add(season)
            }
        }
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
    season.type = "season"

    for (episodeNode in fullSeasonNodeFragment.episodes!!) {
        val episode = createEpisodeFromFragment(episodeNode!!.episodeNodeFragment)
        season.episodes.add(episode)
    }
    return season
}

fun createEnclosureFromFragment(enclosureNodeFragment: EnclosureNodeFragment) : Enclosure {
    val enclosure = Enclosure()
    enclosure.id = enclosureNodeFragment.id
    enclosure.name= ""
    enclosure.contentType = enclosureNodeFragment.contentType
    enclosure.url = enclosureNodeFragment.url
    enclosure.episode = null
    enclosure.license = null
    enclosure.type = "enclosure"
    return enclosure
}
fun createSegmentFromFragment(segmentNodeFragment: SegmentNodeFragment) : Segment {
    val genericNodeFragment = segmentNodeFragment.genericNodeFragment
    val segment = Segment()
    segment.name=genericNodeFragment.name!!
    segment.position = segmentNodeFragment.position.toLong()
    segment.imageUrl = genericNodeFragment.imageUrl
    segment.description = genericNodeFragment.description
    segment.duration = segmentNodeFragment.duration.toLong()
    segment.canvasObject = null
    segment.colorHex = genericNodeFragment.colorHex
    segment.enclosure = null
    segment.id = genericNodeFragment.id
    segment.isVisual = false
    segment.segmentType = "segment"
    segment.type = "segment"
    return segment
}

fun createEpisodeFromFragment(episodeNodeFragment: EpisodeNodeFragment) : Episode {
    val genericNodeFragment = episodeNodeFragment.genericNodeFragment
    val episode = Episode()
    episode.id=genericNodeFragment.id
    episode.name=genericNodeFragment.name!!
    episode.description = genericNodeFragment.description
    episode.imageUrl =  genericNodeFragment.imageUrl
    episode.colorHex =genericNodeFragment.colorHex
    episode.uri = "skyloft:episode:${genericNodeFragment.id}"
    episode.type = "episode"
    episode.season = createSeasonFromFragment(
        episodeNodeFragment.season!!.seasonNodeFragment
    )
    episode.number = 0
    episode.published = null
    if (episodeNodeFragment.duration != null) {
    episode.duration = episodeNodeFragment.duration.toLong()
    }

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

fun createBookFromFragment(bookNodeFragment: BookNodeFragment) : Book {
    val genericNodeFragment = bookNodeFragment.genericNodeFragment
    val book = Book()
    book.id = genericNodeFragment.id
    book.name = genericNodeFragment.name!!
    book.description = genericNodeFragment.description
    book.imageUrl =  genericNodeFragment.imageUrl
    book.colorHex =genericNodeFragment.colorHex
    book.uri = "skyloft:book:${genericNodeFragment.id}"
    book.type = "book"
    book.published = null
    return book
}


fun createFullBookFromNode(fullBookNodeFragment: FullBookNodeFragment) : Book {
    val book = createBookFromFragment(fullBookNodeFragment.bookNodeFragment)
    if (fullBookNodeFragment.enclosure != null) {
        val enclosure = createEnclosureFromFragment(fullBookNodeFragment.enclosure.enclosureNodeFragment)
        enclosure.book = book
        book.enclosures.add(
            enclosure
        )
    }
    return book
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
    publisher.type = "publisher"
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
    for (bookNode in searchNodeFragment.books!!) {
        val book = createBookFromFragment(bookNode!!.episodeNodeFragment)
        searchResult.books.add(book)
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

fun createNodeFromFragment(nodeFragment: GenericNodeFragment) : Entity {
    val entity = Entity()
    entity.id = nodeFragment.id
    entity.name = nodeFragment.name!!
    entity.description = nodeFragment.description
    entity.type = nodeFragment.type!!
    return entity
}

fun createFavoriteFromFragment(favoriteNodeFragment: FavoriteNodeFragment) : Favorite {
    val favorite = Favorite()
    favorite.id = favoriteNodeFragment.id
    favorite.node = createNodeFromFragment(favoriteNodeFragment.node!!.genericNodeFragment!!)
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
    playlistEntry.id = playlistEntryNodeFragment.id
    playlistEntry.node = Entity()
    playlistEntry.node!!.id = playlistEntryNodeFragment.node!!.id
    playlistEntry.node!!.name = playlistEntryNodeFragment.node.name!!
    playlistEntry.node!!.colorHex = playlistEntryNodeFragment.node.colorHex!!
    playlistEntry.node!!.imageUrl = playlistEntryNodeFragment.node.imageUrl!!
    for (creatorNode in playlistEntryNodeFragment.node.creators!!) {
        val creator = Creator()
        creator.name = creatorNode!!.name!!
        creator.type = "creator"
        creator.id = creatorNode.id
        playlistEntry.node!!.creators.add(creator)
    }
    return playlistEntry
}

fun createFullPlaylistFromFragment(fullPlaylistNodeFragment: FullPlaylistNodeFragment) : Playlist {
    val playlist = Playlist()
    val genericNodeFragment = fullPlaylistNodeFragment.genericNodeFragment
    playlist.name = genericNodeFragment.name!!
    playlist.id = genericNodeFragment.id
    playlist.type = "playlist"
    for (playlistEntryNode in fullPlaylistNodeFragment.entries!!) {
        var playlistEntry = createPlaylistEntryFromFragment(playlistEntryNode!!.playlistEntryNodeFragment)
        playlist.items.add(playlistEntry)
    }
    return playlist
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
            createFullPlaylistFromFragment(playlistNode.playlist!!.fullPlaylistNodeFragment)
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

    override suspend fun generateAudiobook(name: String, description: String, text: String, language: String): Book? {
        TODO("Not yet implemented")
    }

    override suspend fun logout() {
        TODO("Not yet implemented")
    }

    override suspend fun toggleFollowNode(uri: String) : Follower? {
        val followerNode = apolloClient.mutation(ToggleFollowNodeMutation(uri)).execute().data!!.toggleFollowNode
        return createFollowerFromNodeFragment(followerNode!!.follower!!.followerNodeFragment)
    }

    override suspend fun toggleFavoriteNode(uri: String) : Favorite? {
        val favoriteNode = apolloClient.mutation(ToggleFavoriteNodeMutation(uri)).execute().data!!.toggleFavoriteNode
        return createFavoriteFromFragment(favoriteNode!!.favorite!!.favoriteNodeFragment)
    }

    override suspend fun getMe(): User? {
        val userNode = apolloClient.query(GetMeQuery()).execute().data!!.me
        if (userNode != null) {
            return createUserFromFragment(userNode.userNodeFragment)
        } else {
            return null
        }
    }

    override suspend fun getSeasonById(id: String): Season? {
        val seasonNode = apolloClient.query(GetSeasonByIdQuery(id)).execute().data!!.season
        return createFullSeasonFromFragment(seasonNode!!.fullSeasonNodeFragment)
    }

    override suspend fun getBook(id: String): Book? {
        return try {
            val bookNode = apolloClient.query(GetBookByIdQuery(id)).execute().data!!
            if (bookNode.book != null) {
                return createFullBookFromNode(bookNode.book.fullBookNodeFragment)
            } else {
                return null
            }
        } catch (e :Exception) {
            throw e
        }
    }

    override suspend fun login(username: String, password: String): User? {
        return try {
            val loginResult = apolloClient.mutation(LoginMutation(username, password)).execute().data!!
            val tokenAuth = loginResult.tokenAuth
            if (tokenAuth?.token != null) {
                saveJSONWebToken(tokenAuth.token, context)
                return this.getMe()
            } else {
                return null
            }
        } catch (e :Exception) {
            throw e
        }
    }



    override suspend fun getEnclosure(id: String): Enclosure? {
        val enclosureNode = apolloClient.query(GetEnclosureByIdQuery(id)).execute().data!!
        Log.v("enclosureId", id)
        if (enclosureNode.enclosure != null) {
            return createEnclosureFromFragment(enclosureNode.enclosure!!.enclosureNodeFragment)
        } else {
            return null
        }
    }

    override suspend fun getFavoriteEpisodes(q: String): MutableList<Favorite>? {
        return try {
            val libraryNode = apolloClient.query(GetFavoriteEpisodesQuery()).execute().data!!
            val favorites : MutableList<Favorite> = mutableListOf()
            for (favoriteNode in libraryNode.me!!.episodes!!) {
                val favorite = createFavoriteFromFragment(favoriteNode!!.favoriteNodeFragment)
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
                val follower = createFollowerFromNodeFragment(showNode!!.followerNodeFragment)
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
            e.printStackTrace()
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