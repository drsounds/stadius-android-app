package se.stadius.app.service
import com.apollographql.apollo3.ApolloClient

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.apollographql.apollo3.network.okHttpClient
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import se.stadius.app.*
import se.stadius.app.fragment.*
import se.stadius.app.models.*
import se.stadius.app.type.DateTime

fun createFullPublisherFromFragment(fullPublisherEntityFragment: FullPublisherEntityFragment) : Publisher {
    val publisher = createPublisherFromFragment(fullPublisherEntityFragment.publisherEntityFragment)
    if (fullPublisherEntityFragment.shows != null) {
        for (showEntity in fullPublisherEntityFragment.shows) {
            if (showEntity != null) {
                val show = createShowFromFragment(showEntity.showEntityFragment)
                publisher.shows.add(show)
            }
        }
    }
    return publisher
}

fun createShowFromFragment(showEntityFragment: ShowEntityFragment) : Show {
    var publisher : Publisher? = null
    if (showEntityFragment.publisher != null) {
        publisher = createPublisherFromFragment(showEntityFragment.publisher.publisherEntityFragment)
    }
    val show = Show()
    show.id=showEntityFragment.genericEntityFragment.slug
    show.slug = showEntityFragment.genericEntityFragment.slug
    show.name=showEntityFragment.genericEntityFragment.name!!
    show.type = "show"
    show.isVideo = showEntityFragment.isVideo
    show.rssFeedUrl = showEntityFragment.rssFeedUrl
    show.isFollowing = showEntityFragment.isFollowing!!
    if (showEntityFragment.genericEntityFragment.description != null) {
        show.description = showEntityFragment.genericEntityFragment.description
    }
    if (showEntityFragment.genericEntityFragment.imageUrl != null) {
        show.imageUrl = showEntityFragment.genericEntityFragment.imageUrl
    }
    if (showEntityFragment.genericEntityFragment.colorHex != null) {
        show.colorHex = showEntityFragment.genericEntityFragment.colorHex
    }
    show.url = ""
    show.uri = "skyloft:show:${showEntityFragment.genericEntityFragment.slug}"
    show.publisher = publisher
    return show
}

fun createSeasonFromFragment(seasonEntityFragment: SeasonEntityFragment) : Season {
    val season = Season()
    season.id=seasonEntityFragment.genericEntityFragment.slug
    season.slug = seasonEntityFragment.genericEntityFragment.slug
    season.name=seasonEntityFragment.genericEntityFragment.name!!
    season.type = "season"
    if (seasonEntityFragment.genericEntityFragment.description != null) {
        season.description = seasonEntityFragment.genericEntityFragment.description
    }
    if (seasonEntityFragment.genericEntityFragment.imageUrl != null) {
        season.imageUrl = seasonEntityFragment.genericEntityFragment.imageUrl
    }
    if (seasonEntityFragment.genericEntityFragment.colorHex != null)
    season.colorHex = seasonEntityFragment.genericEntityFragment.colorHex
    season.url = ""
    season.uri = "skyloft:season:${seasonEntityFragment.genericEntityFragment.slug}"
    season.show = createShowFromFragment(seasonEntityFragment.show!!.showEntityFragment)
    season.number = seasonEntityFragment.number
    return season
}

fun createFullEpisodeFromFragment(fullEpisodeEntityFragment: FullEpisodeEntityFragment) : Episode {
    val episode = createEpisodeFromFragment(fullEpisodeEntityFragment.episodeEntityFragment)
    if (fullEpisodeEntityFragment.visual != null) {
        episode.visual =
            createEnclosureFromFragment(fullEpisodeEntityFragment.visual.enclosureEntityFragment)
    }
    if (fullEpisodeEntityFragment.enclosure != null) {
        episode.enclosure =
            createEnclosureFromFragment(fullEpisodeEntityFragment.enclosure.enclosureEntityFragment)
        episode.enclosures.add(
            episode.enclosure!!
        )
    }
    if (fullEpisodeEntityFragment.season != null) {
        episode.season = createSeasonFromFragment(fullEpisodeEntityFragment.season.seasonEntityFragment)
        if (fullEpisodeEntityFragment.season.show != null) {
            for (seasonEntity in fullEpisodeEntityFragment.season.show.seasons!!) {
                val season = createSeasonFromFragment(seasonEntity!!.seasonEntityFragment)
                episode.season!!.show!!.seasons.add(season)
            }
        }
    }
    return episode
}

fun createFullShowFromFragment(fullShowEntityFragment: FullShowEntityFragment) : Show {
    val show = createShowFromFragment(fullShowEntityFragment.showEntityFragment)
    for (seasonEntity in fullShowEntityFragment.seasons!!) {
        val season = createSeasonFromFragment(seasonEntity!!.seasonEntityFragment)
        show.seasons.add(season)
    }
    return show
}


fun createFullSeasonFromFragment(fullSeasonEntityFragment: FullSeasonEntityFragment) : Season {
    val seasonEntityFragment = fullSeasonEntityFragment.seasonEntityFragment
    val season = Season()
    season.id=seasonEntityFragment.genericEntityFragment.slug
    season.slug = seasonEntityFragment.genericEntityFragment.slug
    season.name=seasonEntityFragment.genericEntityFragment.name!!
    if (seasonEntityFragment.genericEntityFragment.description != null) {
        season.description = seasonEntityFragment.genericEntityFragment.description
    }
    if (seasonEntityFragment.genericEntityFragment.imageUrl != null) {
        season.imageUrl = seasonEntityFragment.genericEntityFragment.imageUrl
    }
    if (seasonEntityFragment.genericEntityFragment.colorHex != null) {
        season.colorHex = seasonEntityFragment.genericEntityFragment.colorHex
    }
    season.url = ""
    season.uri = "skyloft:season:${seasonEntityFragment.genericEntityFragment.slug}"
    season.show = createShowFromFragment(seasonEntityFragment.show!!.showEntityFragment)
    season.number = seasonEntityFragment.number
    season.type = "season"

    for (episodeEntity in fullSeasonEntityFragment.episodes!!) {
        val episode = createEpisodeFromFragment(episodeEntity!!.episodeEntityFragment)
        if (episode.enclosure == null) {
            throw java.lang.NullPointerException("Enclosure is null")
        }
        season.episodes.add(episode)
    }
    return season
}



fun createConsumableFromFragment(consumableEntityFragment: GenericConsumableEntityFragment) : ConsumableCreativeNode {
    val consumable = ConsumableCreativeNode()
    consumable.id = consumableEntityFragment.genericEntityFragment!!.id
    consumable.slug = consumableEntityFragment.genericEntityFragment.slug
    consumable.name = consumableEntityFragment.genericEntityFragment.name!!
    consumable.type = "episode"
    if (consumableEntityFragment.genericEntityFragment.imageUrl != null) {
        consumable.imageUrl = consumableEntityFragment.genericEntityFragment.imageUrl
    }
    if (consumable.belongsTo != null) {
        consumable.belongsTo =
            createEntityFromFragment(consumableEntityFragment.belongsTo!!.genericEntityFragment)
    }
    if (consumable.belongsToContext != null) {
        consumable.belongsToContext =
            createEntityFromFragment(consumableEntityFragment.belongsToContext!!.genericEntityFragment)
    }
    return consumable
}

fun createEnclosureFromFragment(enclosureEntityFragment: EnclosureEntityFragment) : Enclosure {
    val enclosure = Enclosure()
    enclosure.id = enclosureEntityFragment.slug
    enclosure.slug = enclosureEntityFragment.slug
    enclosure.name= ""
    enclosure.contentType = enclosureEntityFragment.contentType
    enclosure.url = enclosureEntityFragment.url
    if (enclosureEntityFragment.consumable != null) {
        enclosure.consumable = createConsumableFromFragment(enclosureEntityFragment.consumable.genericConsumableEntityFragment)
    } else {
        enclosure.consumable = null
    }
    enclosure.license = null
    enclosure.type = "enclosure"
    return enclosure
}

fun createSegmentFromFragment(segmentEntityFragment: SegmentEntityFragment): Segment {
    val genericEntityFragment = segmentEntityFragment.genericEntityFragment
    val segment = Segment()
    segment.name=genericEntityFragment.name!!
    segment.slug=genericEntityFragment.slug
    segment.position = segmentEntityFragment.position.toLong()
    if (genericEntityFragment.imageUrl != null) {
        segment.imageUrl = genericEntityFragment.imageUrl
    }
    if (genericEntityFragment.description != null) {
        segment.description = genericEntityFragment.description
    }
    segment.duration = segmentEntityFragment.duration.toLong()
    segment.canvasObject = null
    if (genericEntityFragment.colorHex != null) {
        segment.colorHex = genericEntityFragment.colorHex
    }
    segment.enclosure = null
    segment.id = genericEntityFragment.slug
    segment.isVisual = false
    segment.segmentType = "segment"
    segment.type = "segment"
    return segment
}

fun createEpisodeFromFragment(episodeEntityFragment: EpisodeEntityFragment) : Episode {
    val genericEntityFragment = episodeEntityFragment.genericEntityFragment
    val episode = Episode()
    episode.id=genericEntityFragment.slug
    episode.slug = genericEntityFragment.slug
    if (genericEntityFragment.name != null) {
        episode.name = genericEntityFragment.name
    }
    if (genericEntityFragment.description != null) {
        episode.description = genericEntityFragment.description
    }
    if (genericEntityFragment.imageUrl != null) {
        episode.imageUrl = genericEntityFragment.imageUrl
    }
    if (genericEntityFragment.colorHex != null) {
        episode.colorHex = genericEntityFragment.colorHex
    }
    episode.uri = "skyloft:episode:${genericEntityFragment.slug}"
    episode.type = "episode"
    if (episodeEntityFragment.isFavorite != null) {
        episode.isFavorite = episodeEntityFragment.isFavorite
    }
    episode.season = createSeasonFromFragment(
        episodeEntityFragment.season!!.seasonEntityFragment
    )
    episode.number = 0
    episode.published = episodeEntityFragment.published
    if (episodeEntityFragment.duration != null) {
    episode.duration = episodeEntityFragment.duration.toLong()
    }

    if (episodeEntityFragment.enclosure != null) {
        val enclosure = createEnclosureFromFragment(episodeEntityFragment.enclosure.enclosureEntityFragment)
        enclosure.consumable = episode
        episode.enclosure = enclosure
        episode.enclosures.add(
            enclosure
        )
    } else {
        throw java.lang.NullPointerException("Enclosure is NULL")
    }
    if (episodeEntityFragment.segments != null) {
        for (segmentEntity in episodeEntityFragment.segments) {
            episode.segments.add(
                createSegmentFromFragment(segmentEntity!!.segmentEntityFragment)
            )
        }
    }
    return episode
}

fun createBookFromFragment(bookEntityFragment: BookEntityFragment) : Book {
    val genericEntityFragment = bookEntityFragment.genericEntityFragment
    val book = Book()
    book.id = genericEntityFragment.slug
    book.slug = genericEntityFragment.slug
    book.name = genericEntityFragment.name!!
    if (genericEntityFragment.description != null) {
        book.description = genericEntityFragment.description
    }
    if (genericEntityFragment.imageUrl != null) {
        book.imageUrl = genericEntityFragment.imageUrl
    }
    if (genericEntityFragment.colorHex != null) {
        book.colorHex = genericEntityFragment.colorHex
    }
    book.uri = "skyloft:book:${genericEntityFragment.slug}"
    book.type = "book"
    book.published = null
    return book
}


fun createFullBookFromEntity(fullBookEntityFragment: FullBookEntityFragment) : Book {
    val book = createBookFromFragment(fullBookEntityFragment.bookEntityFragment)
    if (fullBookEntityFragment.enclosure != null) {
        val enclosure = createEnclosureFromFragment(fullBookEntityFragment.enclosure.enclosureEntityFragment)
        enclosure.book = book
        book.enclosures.add(
            enclosure
        )
    }
    return book
}


fun createFullHubFromFragment(fullHubEntityFragment: FullHubEntityFragment) : Hub {
    val hub = createHubFromFragment(fullHubEntityFragment.hubEntityFragment)
    for (blockEntity in fullHubEntityFragment.blocks!!) {
        val block = createBlockFromFragment(blockEntity!!.blockEntityFragment)
        for (blockItemEntity in blockEntity.items!!) {
            val blockItem = createBlockItemFromFragment(blockItemEntity!!.blockItemEntityFragment)
            block.objects.add(blockItem)
        }
        hub.objects.add(block)
    }
    for (subHubEntity in fullHubEntityFragment.hubs!!) {
        val subHub = createHubFromFragment(subHubEntity!!.hubEntityFragment)
        for (subSubHubEntity in subHubEntity.hubs!!) {
            val subSubHub = createHubFromFragment(subSubHubEntity!!.hubEntityFragment)
            subHub.hubs.add(subSubHub)
        }
        hub.hubs.add(subHub)
    }
    return hub
}



fun createFullCategoryFromFragment(fullCategoryEntityFragment: FullCategoryEntityFragment) : Category {
    val category = createCategoryFromFragment(fullCategoryEntityFragment.categoryEntityFragment)
    for (subCategoryEntity in fullCategoryEntityFragment.categories!!) {
        val subCategory = createCategoryFromFragment(subCategoryEntity!!.categoryEntityFragment)
        for (subSubCategoryEntity in subCategoryEntity.categories!!) {
            val subSubCategory = createCategoryFromFragment(subSubCategoryEntity!!.categoryEntityFragment)
            subCategory.categories.add(subSubCategory)
            Log.v("subSubCategory", subSubCategory.name)
        }
        category.categories.add(subCategory)
    }
    if (fullCategoryEntityFragment.shows != null) {
        for (showEntity in fullCategoryEntityFragment.shows) {
            if (showEntity != null) {
                val show = createShowFromFragment(showEntity.showEntityFragment)
                category.shows.add(show)
            }
        }
    }
    return category
}


fun createCategoryFromFragment(categoryEntityFragment: CategoryEntityFragment) : Category {
    val genericEntityFragment = categoryEntityFragment.genericEntityFragment
    val category = Category()
    category.name = genericEntityFragment.name!!
    if (genericEntityFragment.description != null) {
        category.description = genericEntityFragment.description
    }
    if (categoryEntityFragment.categoryType != null) {
        Log.v("categoryType", categoryEntityFragment.categoryType)
        category.categoryType = categoryEntityFragment.categoryType
    }
    if (categoryEntityFragment.node != null) {
        if (categoryEntityFragment.node.genericEntityFragment != null) {
            category.node =
                createEntityFromFragment(categoryEntityFragment.node.genericEntityFragment)
        }
    }
    if (categoryEntityFragment.categoryType != null) {
        category.categoryType = categoryEntityFragment.categoryType
    }
    if (categoryEntityFragment.uri != null) {
        category.uri = categoryEntityFragment.uri
    } else {
        category.uri = "skyloft:category:${genericEntityFragment.slug}"
    }
    if (genericEntityFragment.imageUrl != null) {
        category.imageUrl = genericEntityFragment.imageUrl
    }
    if (genericEntityFragment.colorHex != null) {
        category.colorHex = genericEntityFragment.colorHex
    }
    if (genericEntityFragment.headerImageUrl != null) {
        category.headerImageUrl = genericEntityFragment.headerImageUrl
    }
    category.type = "category"
    category.slug = categoryEntityFragment.genericEntityFragment.slug
    return category
}

fun createHubFromFragment(hubEntityFragment: HubEntityFragment) : Hub {
    val genericEntityFragment = hubEntityFragment.genericEntityFragment
    val hub = Hub()
    hub.name = genericEntityFragment.name!!
    hub.description = genericEntityFragment.description!!
    hub.subType = hubEntityFragment.type!!
    hub.uri = "skyloft:hub:${genericEntityFragment.slug}"
    if (genericEntityFragment.imageUrl != null) {
        hub.imageUrl = genericEntityFragment.imageUrl
    }
    hub.colorHex = genericEntityFragment.colorHex!!
    hub.sponsor = null
    hub.type = "hub"
    hub.slug = hubEntityFragment.genericEntityFragment.slug
    return hub
}

fun createBlockFromFragment(blockEntityFragment: BlockEntityFragment) : CanvasObject {
    val genericEntityFragment = blockEntityFragment.genericEntityFragment
    val canvasObject = CanvasObject()
    canvasObject.sponsor = null
    canvasObject.slug = blockEntityFragment.genericEntityFragment.slug
    canvasObject.colorHex = genericEntityFragment.colorHex!!
    canvasObject.imageUrl = blockEntityFragment.genericEntityFragment.imageUrl!!
    canvasObject.description = blockEntityFragment.genericEntityFragment.description!!
    canvasObject.uri = "skyloft:block:${blockEntityFragment.genericEntityFragment.slug}"
    canvasObject.type = blockEntityFragment.blockType!!
    canvasObject.name = genericEntityFragment.name!!
    canvasObject.objects = mutableListOf()
    canvasObject.subType = ""
    return canvasObject
}

fun createBlockItemFromFragment(blockItemEntityFragment: BlockItemEntityFragment) : CanvasObject {
    val canvasObject = CanvasObject()
    canvasObject.imageUrl = blockItemEntityFragment.genericEntityFragment.imageUrl!!
    canvasObject.slug = blockItemEntityFragment.genericEntityFragment.slug
    canvasObject.description = blockItemEntityFragment.genericEntityFragment.description!!
    canvasObject.uri = blockItemEntityFragment.uri!!
    canvasObject.type = blockItemEntityFragment.itemType!!
    canvasObject.name = blockItemEntityFragment.genericEntityFragment.name!!
    canvasObject.objects = mutableListOf()
    canvasObject.subType = blockItemEntityFragment.itemType
    return canvasObject
}

fun createPublisherFromFragment(publisherEntityFragment: PublisherEntityFragment) : Publisher {
    val genericEntityFragment = publisherEntityFragment.genericEntityFragment
    val publisher = Publisher()
    publisher.id=genericEntityFragment.slug
    publisher.slug = genericEntityFragment.slug
    publisher.name=genericEntityFragment.name!!
    publisher.privacyPolicyUrl = null
    publisher.termsOfUseUrl = null
    publisher.url = ""
    publisher.email = null
    publisher.type = "publisher"
    return publisher
}

fun createPlaylistFromFragment(playlistEntityFragment: PlaylistEntityFragment) : Playlist {
    val playlist = Playlist()
    val nodeEntityFragment = playlistEntityFragment.genericEntityFragment
    playlist.name = nodeEntityFragment.name!!
    if (nodeEntityFragment.description != null) {
        playlist.description = nodeEntityFragment.description
    }
    if (nodeEntityFragment.imageUrl != null) {
        playlist.imageUrl = nodeEntityFragment.imageUrl
    }
    playlist.slug = nodeEntityFragment.slug
    playlist.type = "playlist"
    playlist.published = nodeEntityFragment.published
    if (playlistEntityFragment.isFavorite != null) {
        playlist.isFavorite = playlistEntityFragment.isFavorite
    } else {
        Log.v("PlaylistEntityFragment","Could not load isFavorite attribute on Playlist")
    }
    //    playlist.isFollowing = playlistEntityFragment.isFollowing
    return playlist
}
fun createFullPlaylistFromFragment(fullPlaylistEntityFragment: FullPlaylistEntityFragment) : Playlist {
    val playlist = createPlaylistFromFragment(fullPlaylistEntityFragment.playlistEntityFragment)
    if (fullPlaylistEntityFragment.entries != null) {
        for (entry in fullPlaylistEntityFragment.entries) {

            if (entry != null) {
                val playlistEntry =
                    createPlaylistEntryFromFragment(entry.playlistEntryEntityFragment)
               playlist.entries.add(playlistEntry)
            } else {
                Log.v("Playlist", "could not load playlist entry")

            }
        }
    } else {
        Log.v("Playlist", "Lacks entries")
    }
    return playlist
}


fun createSearchResultFromFragment(searchEntityFragment: SearchEntityFragment) : SearchResult {
    val searchResult = SearchResult()
    searchResult.q = searchEntityFragment.q!!
    searchResult.slug = searchEntityFragment.q
    for (segmentEntity in searchEntityFragment.segments!!) {
        val segment = createSegmentFromFragment(segmentEntity!!.segmentEntityFragment)
        searchResult.segments.add(segment)
    }
    for (showEntity in searchEntityFragment.shows!!) {
        val show = createShowFromFragment(showEntity!!.showEntityFragment)
        searchResult.shows.add(show)
    }
    for (episodeEntity in searchEntityFragment.episodes!!) {
        val episode = createEpisodeFromFragment(episodeEntity!!.episodeEntityFragment)
        searchResult.episodes.add(episode)
    }
    for (bookEntity in searchEntityFragment.books!!) {
        val book = createBookFromFragment(bookEntity!!.bookEntityFragment)
        searchResult.books.add(book)
    }
    for (publisherEntity in searchEntityFragment.publishers!!) {
        val publisher = createPublisherFromFragment(publisherEntity!!.publisherEntityFragment)
        searchResult.publishers.add(publisher)
    }
    for (categoryEntity in searchEntityFragment.categories!!) {
        val category = createCategoryFromFragment(categoryEntity!!.categoryEntityFragment)
        searchResult.categories.add(category)
    }
    for (playlistEntity in searchEntityFragment.playlists!!) {
        val playlist = createPlaylistFromFragment(playlistEntity!!.playlistEntityFragment)
        searchResult.playlists.add(playlist)
    }
    for (trackEntity in searchEntityFragment.tracks!!) {
        val track = createTrackFromFragment(trackEntity!!.trackEntityFragment)
        searchResult.tracks.add(track)
    }
    for (releaseEntity in searchEntityFragment.releases!!) {
        val release = createReleaseFromFragment(releaseEntity!!.releaseEntityFragment)
        searchResult.releases.add(release)
    }
    return searchResult
}


fun getUserSession(context: Context): UserSession? {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)
    val gson = Gson()
    val strSession = prefs.getString("session", null) ?: return null
    return try {
        gson.fromJson(strSession, UserSession::class.java)
    } catch (e: Exception) {
        null
    }
}

/*
fun saveUserSession(value : UserSession?, context : Context) {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)
    with (prefs.edit()) {
        if (value != null) {
            val gson = Gson()
            val strSession = gson.toJson(value)
            putString("session", strSession)
        } else {
            remove("session")
        }
        apply()
    }
}
*/

fun getAccessToken(context: Context): String? {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)
    return prefs.getString("token", null)
}

fun saveAccessToken(value : String?, context : Context) {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)
    with (prefs.edit()) {
        if (value != null) {
            putString("token", value)
        } else {
            remove("token")
        }
        apply()
    }
}

fun createFollowerFromEntityFragment(followerEntityFragment: FollowerEntityFragment) : Follower {
    val follower = Follower()
    val containerEntityFragment = followerEntityFragment.containerEntityFragment
    if (containerEntityFragment.node != null) {
        follower.node = createEntityFromFragment(containerEntityFragment.node.genericEntityFragment)
    }
    follower.slug = containerEntityFragment.slug
    follower.id = containerEntityFragment.slug
    return follower
}

fun createEntityFromFragment(entityFragment: GenericEntityFragment) : Node {
    val entity = Node()
    entity.id = entityFragment.slug
    entity.slug = entityFragment.slug
    entity.slug = entityFragment.slug
    if (entityFragment.imageUrl != null) {
        entity.imageUrl = entityFragment.imageUrl
    }
    entity.name = entityFragment.name!!
    if (entityFragment.description != null) {
        entity.description = entityFragment.description
    }
    entity.type = entityFragment.type!!
    return entity
}

fun createFavoriteFromFragment(favoriteEntityFragment: FavoriteEntityFragment) : Favorite {
    val favorite = Favorite()
    favorite.id = favoriteEntityFragment.slug
    favorite.slug = favoriteEntityFragment.slug
    if (favoriteEntityFragment.node?.genericEntityFragment != null) {
        favorite.node =
            createEntityFromFragment(favoriteEntityFragment.node.genericEntityFragment)
    }
    return favorite
}

fun createUserFromFragment(userEntityFragment: UserEntityFragment) : User {
    return User(
        id=userEntityFragment.slug,
        slug=userEntityFragment.slug,
        username=userEntityFragment.username,
        imageUrl = ""
    )
}

fun createFullSegmentFromFragment(fullSegmentEntityFragment: FullSegmentEntityFragment) : Segment {
    val segment = createSegmentFromFragment(fullSegmentEntityFragment.segmentEntityFragment)
    if (fullSegmentEntityFragment.enclosure != null) {
        segment.enclosure =
            createEnclosureFromFragment(fullSegmentEntityFragment.enclosure.enclosureEntityFragment)
    }
    return segment
}

fun createFullReleaseFromFragment(fullReleaseEntityFragment: FullReleaseEntityFragment) : Release {
    val release = createReleaseFromFragment(fullReleaseEntityFragment.releaseEntityFragment)
    if (fullReleaseEntityFragment.tracks != null) {
        for (trackEntity in fullReleaseEntityFragment.tracks) {
            if (trackEntity != null) {
                val track = createTrackFromFragment(trackEntity.trackEntityFragment)
                release.tracks.add(track)
            }
        }
    }
    return release
}

fun createReleaseFromFragment(releaseEntityFragment: ReleaseEntityFragment) : Release {
    val release = Release()
    val entityFragment  = releaseEntityFragment.genericEntityFragment
    if (entityFragment.name != null) {
        release.name = entityFragment.name
    }
    release.type = "release"
    release.id = entityFragment.id
    release.slug = entityFragment.slug
    if (entityFragment.description != null) {
        release.description = entityFragment.description
    }
    return release
}
fun createFullTrackFromFragment(fullTrackEntityFragment: FullTrackEntityFragment): Track {
    return createTrackFromFragment(fullTrackEntityFragment.trackEntityFragment)
}

fun createTrackFromFragment(trackEntityFragment: TrackEntityFragment): Track {
    val track = Track()
    val entityFragment  = trackEntityFragment.genericEntityFragment
    if (entityFragment.name != null) {
        track.name = entityFragment.name
    }
    track.type = "track"
    track.id = entityFragment.id
    track.number = 0 //trackEntityFragment.number
    track.slug = entityFragment.slug
    if (entityFragment.description != null) {
        track.description = entityFragment.description
    }
    if (trackEntityFragment.recording != null) {
        track.recording = createRecordingFromFragment(trackEntityFragment.recording.recordingEntityFragment)
    }
    if (trackEntityFragment.release != null) {
        track.release = createReleaseFromFragment(trackEntityFragment.release.releaseEntityFragment)
    }
    return track
}

fun createRecordingFromFragment(recordingEntityFragment: RecordingEntityFragment) : Recording {
    val recording = Recording()
    val entityFragment  = recordingEntityFragment.genericEntityFragment
    if (entityFragment.name != null) {
        recording.name = entityFragment.name
    }
    recording.type = "recording"
    recording.id = entityFragment.id
    recording.slug = entityFragment.slug
    if (entityFragment.description != null) {
        recording.description = entityFragment.description
    }
    if (recordingEntityFragment.enclosure != null) {
        recording.enclosure = createEnclosureFromFragment(recordingEntityFragment.enclosure.enclosureEntityFragment)
    }
    return recording
}

fun createPlaylistEntryFromFragment(playlistEntryEntityFragment: PlaylistEntryEntityFragment) : PlaylistEntry {
    val playlistEntry = PlaylistEntry()
    playlistEntry.id = playlistEntryEntityFragment.slug
    playlistEntry.slug = playlistEntryEntityFragment.slug
    playlistEntry.node = Node()

    if (playlistEntryEntityFragment.node != null) {
        val node = createEntityFromFragment(playlistEntryEntityFragment.node.genericEntityFragment)
        playlistEntry.node = node
        playlistEntry.uri = node.uri
    } else {
        Log.v("Playlist entry node", "Could not playlist entry node")
    }
        /*for (creatorEntity in playlistEntryEntityFragment.node!!.creators!!) {
        val creator = Creator()
        creator.name = creatorEntity!!.name!!
        creator.type = "creator"
        creator.id = creatorEntity.slug!!
        playlistEntry.node!!.creators.add(creator)
    }*/
    return playlistEntry
}


/**
 * The original Stadius backend (GraphQL at graph.skyloft.nu), offline since
 * 2026. Not registered in StadiusServices; kept for reference.
 */
class SkyloftStadiusService(val context: Context) :
    ShowStadiusService, BrowseStadiusService, LibraryStadiusService, PlaylistStadiusService, MusicStadiusService {
    override val id = "skyloft"
    override val name = "Skyloft"

    private val apolloClient : ApolloClient
    init {
        val logging = HttpLoggingInterceptor()
        logging.level = (HttpLoggingInterceptor.Level.BODY)
        val okHttpClient = OkHttpClient.Builder()
            .addNetworkInterceptor { chain ->
                var requestBuild = chain.request().newBuilder()
                val accessToken = getAccessToken(context)
                if (accessToken != null) {
                    requestBuild = requestBuild.addHeader(
                        "Authorization",
                        "jwt $accessToken"
                    )
                }
                val request = requestBuild.build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .build()
        apolloClient = ApolloClient
            .Builder()
            .serverUrl("https://graph.skyloft.nu/graphql/")
            .okHttpClient(okHttpClient)
            .addCustomScalarAdapter(DateTime.type, DateAdapter())
            .build()
    }

    override suspend fun getPlaylist(id: String): Playlist? {
        return try {
            val playlistEntity = apolloClient.query(GetPlaylistByIdQuery(id)).execute().data!!
            createFullPlaylistFromFragment(playlistEntity.playlist!!.fullPlaylistEntityFragment)
        } catch (e : Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            return null
        }
    }
    
    override suspend fun getTrack(id: String): Track? {
        return try {
            val trackEntity = apolloClient.query(GetTrackByIdQuery(id)).execute().data!!
            createFullTrackFromFragment(trackEntity.track!!.fullTrackEntityFragment)
        } catch (e : Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            return null
        }
    }

    override suspend fun getRelease(id: String): Release? {
        return try {
            val releaseEntity = apolloClient.query(GetReleaseByIdQuery(id)).execute().data!!
            createFullReleaseFromFragment(releaseEntity.release!!.fullReleaseEntityFragment)
        } catch (e : Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            return null
        }
    }
    override suspend fun getPublisher(id: String): Publisher? {
        return try {
            val publisherEntity = apolloClient.query(GetPublisherByIdQuery(id)).execute().data!!.publisher!!
            return createFullPublisherFromFragment(publisherEntity.fullPublisherEntityFragment)
        } catch (e: Exception) {
            null
        }
    }
    override suspend fun register(
        invitationCode: String,
        email: String,
        username: String,
        password: String
    ) {

    }
    override suspend fun resetPassword(email: String) {

    }
    override suspend fun registerShowFeed(url: String): Show? {
        return try {
            val registerShowEntity = apolloClient.mutation(RegisterShowFeedMutation(url)).execute().data!!
            val show = createShowFromFragment(registerShowEntity.registerShowFeed!!.show!!.showEntityFragment)
            show
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            e.printStackTrace()
            null
        }
    }
    override suspend fun registerStream(uri: String): Stream? {
        return try {
            val streamEntity = apolloClient.mutation(RegisterStreamMutation(uri)).execute().data!!
            null
        } catch (e: Exception) {
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            e.printStackTrace()
            null
        }
    }

    override suspend fun getSegment(id: String): Segment? {
        return try {
            val segmentEntity = apolloClient.query(GetSegmentByIdQuery(id)).execute().data!!
            createFullSegmentFromFragment(segmentEntity.segment!!.fullSegmentEntityFragment)
        } catch (e: Exception) {
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            e.printStackTrace()
            null
        }
    }

    override suspend fun getCategories(): List<Category>? {
        return try {
            val categoriesEntity = apolloClient.query(GetCategoriesQuery()).execute().data!!
            val categories = mutableListOf<Category>()
            for (categoryNode in categoriesEntity.categories!!) {
                categories.add(
                    createCategoryFromFragment(categoryNode!!.categoryEntityFragment)
                )
            }
            categories
        } catch (e : Exception) {
            e.printStackTrace()
            //Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            return null
        }
    }

    override suspend fun getCategory(id: String): Category? {
        return try {
            val categoryEntity = apolloClient.query(GetCategoryByIdQuery(id)).execute().data!!
            createFullCategoryFromFragment(categoryEntity.category!!.fullCategoryEntityFragment)
        } catch (e : Exception) {
            e.printStackTrace()
            //Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            return null
        }
    }

    override suspend fun getHub(id: String): Hub? {
        return try {
            val hubEntity = apolloClient.query(GetHubByIdQuery(id)).execute().data!!
            createFullHubFromFragment(hubEntity.hub!!.fullHubEntityFragment)
        } catch (e : Exception) {
            e.printStackTrace()
            //Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            return null
        }
    }

    override suspend fun generateAudiobook(language: String, name: String, description: String, text: String): Book? {
        TODO("Not yet implemented")
    }

    override suspend fun logout() {
        TODO("Not yet implemented")
    }

    override suspend fun getOwnPlaylists(): List<Playlist>? {
        return try {
            val playlistsResult = apolloClient.query(GetMyOwnPlaylistsQuery())
                .execute().data!!.me!!.playlists
            if (playlistsResult != null) {
                val playlistEntries = mutableListOf<Playlist>()
                for (playlistEntity in playlistsResult) {
                    if (playlistEntity == null) {
                        throw Exception("Playlist entity fragment is null")
                    }
                    val playlistEntry = createPlaylistFromFragment(
                        playlistEntity.playlistEntityFragment
                    )
                    playlistEntries.add(playlistEntry)
                }
                return playlistEntries
            } else {
                null
            }
        } catch (e : Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error loading playlist", Toast.LENGTH_SHORT).show()
            null
        }
    }

    override suspend fun addNodeToPlaylist(uri: String, playlistId: String, pos: Int): PlaylistEntry? {
        return try {
            val playlistEntryEntity = apolloClient.mutation(AddNodeToPlaylistMutation(uri, playlistId, pos))
                .execute().data!!.addNodeToPlaylist
            createPlaylistEntryFromFragment(playlistEntryEntity!!.playlistEntry!!.playlistEntryEntityFragment)
        } catch (e : Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            null
        }
    }

    override suspend fun updatePlaylist(playlistId: String, name: String, description: String): Playlist? {
        TODO("Not yet implemented")
    }

    override suspend fun removeEntryFromPlaylist(playlistId: String, entryId: String): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun moveEntry(playlistId: String, entryId: String, toPosition: Int): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun reorderEntries(playlistId: String, orderedEntryIds: List<String>): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun toggleFollowNode(uri: String) : Follower? {
        return try {
            val followerEntity = apolloClient.mutation(ToggleFollowNodeMutation(uri))
                .execute().data!!.toggleFollowNode

            createFollowerFromEntityFragment(followerEntity!!.follower!!.followerEntityFragment)
        } catch (e : Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            null
        }
    }

    override suspend fun toggleFavoriteNode(uri: String) : Favorite? {
        return try {
            val favoriteEntity = apolloClient.mutation(ToggleFavoriteNodeMutation(uri))
                .execute().data!!.toggleFavoriteNode

            createFavoriteFromFragment(favoriteEntity!!.favorite!!.favoriteEntityFragment)
        } catch (e : Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            null
        }
    }

    override suspend fun getMe(): User? {
        val userEntity = apolloClient.query(GetMeQuery()).execute().data!!.me
        return if (userEntity != null) {
            createUserFromFragment(userEntity.userEntityFragment)
        } else {
            null
        }
    }

    override suspend fun getSeasonById(id: String): Season? {
        return try {
            val seasonEntity = apolloClient.query(GetSeasonByIdQuery(id)).execute().data!!.season

            if (seasonEntity != null) {
                createFullSeasonFromFragment(seasonEntity.fullSeasonEntityFragment)
            } else {
                null
            }
        } catch (e : Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            null
        }
    }

    override suspend fun getBook(id: String): Book? {
        return try {
            val bookEntity = apolloClient.query(GetBookByIdQuery(id)).execute().data!!
            if (bookEntity.book != null) {
                return createFullBookFromEntity(bookEntity.book.fullBookEntityFragment)
            } else {
                return null
            }
        } catch (e :Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            null
        }
    }

    override suspend fun login(username: String, password: String): String? {
        return try {
            val result = apolloClient.mutation(LoginMutation(username, password)).execute().data!!
            val tokenAuth = result.tokenAuth
            if (tokenAuth?.token != null) {
                return tokenAuth.token
            } else {
                return null
            }
        } catch (e :Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            null
        }
    }

    override suspend fun deletePlaylist(playlistId: String): Playlist? {
        return try {
            val deletePlaylistEntity =
                apolloClient.mutation(DeletePlaylistMutation(playlistId)).execute().data!!
            if (deletePlaylistEntity.deletePlaylist!!.playlist != null) {
                createPlaylistFromFragment(deletePlaylistEntity.deletePlaylist.playlist!!.playlistEntityFragment)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun createPlaylist(name: String, description: String): Playlist? {
        return try {
            val createPlaylistEntity =
                apolloClient.mutation(CreatePlaylistMutation(name = name, description = description)).execute().data!!

            if (createPlaylistEntity.createPlaylist!!.playlist != null) {
                createPlaylistFromFragment(createPlaylistEntity.createPlaylist.playlist!!.playlistEntityFragment)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun getEnclosure(id: String): Enclosure? {
        return try {
            val enclosureEntity = apolloClient.query(GetEnclosureByIdQuery(id)).execute().data!!

            Log.v("enclosureId", id)
            if (enclosureEntity.enclosure != null) {
                createEnclosureFromFragment(enclosureEntity.enclosure.enclosureEntityFragment)
            } else {
                null
            }
        } catch (e : Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            null
        }
    }

    override suspend fun getFavoriteEpisodes(q: String): MutableList<Favorite>? {
        return try {
            val libraryEntity = apolloClient.query(GetFavoriteEpisodesQuery()).execute().data!!
            val favorites : MutableList<Favorite> = mutableListOf()
            for (favoriteEntity in libraryEntity.me!!.episodes!!) {
                val favorite = createFavoriteFromFragment(favoriteEntity!!.favoriteEntityFragment)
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
            val segment = createSegmentFromFragment(createSegmentResult.createSegment!!.segment!!.segmentEntityFragment)
            segment
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun getFollowingShows(q: String): MutableList<Follower>? {
        return try {
            val libraryEntity = apolloClient.query(GetFollowingShowsQuery()).execute().data!!
            val shows : MutableList<Follower> = mutableListOf()
            for (showEntity in libraryEntity.me!!.shows!!) {
                val follower = createFollowerFromEntityFragment(showEntity!!.followerEntityFragment)
                shows.add(follower)
            }
            shows
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getShow(id: String, refresh: Boolean): Show? {
        return try {
            val showEntity = apolloClient.query(GetShowByIdQuery(id)).execute().data!!.show!!
            return createFullShowFromFragment(showEntity.fullShowEntityFragment)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getCurrentUser(): User? {
        return try {
            val token = getUserSession(context)

            if (token != null) {
                val userEntity = apolloClient.query(GetMeQuery()).execute().data!!
                createUserFromFragment(userEntity.me!!.userEntityFragment)
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            null
        }
    }

    override suspend fun search(q: String, type: String?): SearchResult? {
        return try {
            val searchResultEntity = apolloClient.query(SearchQuery(q.replace("\n", ""))).execute().data!!
            return createSearchResultFromFragment(searchResultEntity.search!!.searchEntityFragment)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Oops! An error occurred", Toast.LENGTH_LONG).show()
            null
        }
    }

    override suspend fun getEpisode(id: String, refresh: Boolean): Episode? {
        return try {
            val episodeEntity = apolloClient.query(GetEpisodeByIdQuery(id)).execute().data!!.episode
            return createFullEpisodeFromFragment(episodeEntity!!.fullEpisodeEntityFragment)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun getPublisherById(id: String): Publisher? {
        TODO("Not yet implemented")
    }

}