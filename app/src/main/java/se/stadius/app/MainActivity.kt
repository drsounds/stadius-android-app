package se.stadius.app

import se.stadius.app.features.manage_channels.ChannelBroadcastsScreen
import se.stadius.app.features.manage_content.EditVerticalScreen
import se.stadius.app.features.manage_channels.EditChannelScreen
import se.stadius.app.features.manage_channels.MANAGE_CHANNELS_ROUTE
import se.stadius.app.features.manage_channels.ManageChannelsScreen
import se.stadius.app.deeplink.SpacifyServiceProvider
import se.stadius.app.features.vertical.VerticalFeedActivity
import se.stadius.app.features.upload_video.VideoUploads
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import se.stadius.app.features.splash.SplashScreen
import java.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.preference.PreferenceManager
import coil.annotation.ExperimentalCoilApi
import com.facebook.stetho.Stetho
import getBackgroundColor
import se.stadius.app.features.book.BookDetailsScreen
import se.stadius.app.features.book.BookDetailsViewModel
import se.stadius.app.features.browse.BrowseScreen
import se.stadius.app.features.browse.BrowseViewModel
import se.stadius.app.features.category.CategoryDetailsScreen
import se.stadius.app.features.category.CategoryDetailsViewModel
import se.stadius.app.features.concerts.CONCERTS_ROUTE
import se.stadius.app.features.concerts.CONCERT_ROUTE
import se.stadius.app.features.concerts.ConcertScreen
import se.stadius.app.features.concerts.ConcertsScreen
import se.stadius.app.features.create_hub.NewHubScreen
import se.stadius.app.features.create_playlist.NewPlaylistScreen
import se.stadius.app.features.upload_video.UploadVideoScreen
import se.stadius.app.features.broadcast.START_LIVESTREAM_ROUTE
import se.stadius.app.features.broadcast.StartLivestreamScreen
import se.stadius.app.features.manage_content.EditContentScreen
import se.stadius.app.features.manage_content.MANAGE_CONTENT_ROUTE
import se.stadius.app.features.manage_content.ManageContentScreen
import se.stadius.app.features.manage_content.ManageShowScreen
import se.stadius.app.features.hub_sections.HubSectionsScreen
import se.stadius.app.features.hub_sections.HubSectionsViewModel
import se.stadius.app.features.discover.DiscoverScreen
import se.stadius.app.features.live.CHANNEL_SCHEDULE_ROUTE
import se.stadius.app.features.live.ChannelScheduleScreen
import se.stadius.app.features.live.ChannelsScreen
import se.stadius.app.features.enclosure.EnclosureScreen
import se.stadius.app.features.enclosure.EnclosureViewModel
import se.stadius.app.features.home.HomeScreen
import se.stadius.app.features.episode.EpisodeDetailsScreen
import se.stadius.app.features.episode.EpisodeDetailsViewModel
import se.stadius.app.features.episode.PlaylistViewModel
import se.stadius.app.features.library.LibraryScreen
import se.stadius.app.features.library.LibraryViewModel
import se.stadius.app.features.login.LoginScreen
import se.stadius.app.features.login.LoginViewModel
import se.stadius.app.features.player.MiniPlayerScreen
import se.stadius.app.cast.Cast
import se.stadius.app.features.player.PlayerScreen
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.features.playlist.PlaylistScreen
import se.stadius.app.features.publisher.PublisherDetailsScreen
import se.stadius.app.features.publisher.PublisherDetailsViewModel
import se.stadius.app.features.register.RegisterScreen
import se.stadius.app.features.release.ReleaseDetailsScreen
import se.stadius.app.features.release.ReleaseDetailsViewModel
import se.stadius.app.features.reset_password.ResetPasswordScreen
import se.stadius.app.features.search.SearchScreen
import se.stadius.app.features.search.SearchViewModel
import se.stadius.app.features.segment.SegmentDetailsScreen
import se.stadius.app.features.segment.SegmentDetailsViewModel
import se.stadius.app.features.settings.SettingsCogBar
import se.stadius.app.features.settings.SettingsScreen
import se.stadius.app.features.settings.SettingsViewModel
import se.stadius.app.plugin.PluginManager
import se.stadius.app.features.show.ShowDetailsScreen
import se.stadius.app.features.show.ShowDetailsViewModel
import se.stadius.app.features.storylet.MiniStoryletPlayerScreen
import se.stadius.app.features.storylet.StoryletScreen
import se.stadius.app.features.storylet.StoryletViewModel
import se.stadius.app.features.theme.ThemeViewModel
import se.stadius.app.features.track.TrackDetailsScreen
import se.stadius.app.features.track.TrackDetailsViewModel
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.ui.theme.StadiusTheme

import se.stadius.app.utils.PaletteViewModel

var globalNavController : NavController? = null
val themeViewModel : ThemeViewModel = ThemeViewModel()
class MainActivity : ComponentActivity() {
    // The service whose sign-in activity (see StadiusService.signInIntent)
    // is showing, so its result goes back to that service.
    private var signingInServiceId: String? = null

    private val serviceSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = signingInServiceId ?: return@registerForActivityResult
        signingInServiceId = null
        settingsViewModel?.completeSignIn(id, result.data)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SIGNING_IN_SERVICE_ID, signingInServiceId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        signingInServiceId = savedInstanceState?.getString(KEY_SIGNING_IN_SERVICE_ID)
        // Diagnostic: an ANR ("Input dispatching timed out ... Waited 5000ms")
        // has been reported when search results load, and a first fix
        // (WebImage's Palette generation moved off the main thread) didn't
        // resolve it. StrictMode logs the exact call site (with a stack
        // trace, under logcat tag "StrictMode") of whatever is still
        // blocking the main thread, instead of guessing further. Remove
        // once the actual cause is found and fixed.
        android.os.StrictMode.setThreadPolicy(
            android.os.StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build()
        )
        var intent = getIntent()
        val uri: Uri? = intent.data
        var startUri : String? = null
        Stetho.initializeWithDefaults(this);
        // spacify:..., https://open.spacify.se/... and provider links (e.g.
        // a YouTube video) opened via ACTION_VIEW.
        val deepLink = DeepLinks.parse(uri?.toString())
        // A vertical's feed page (https://play.spacify.se/play/verticals/<key>) opens its feed.
        val verticalKey = SpacifyServiceProvider.verticalKey(uri?.toString())
        if (verticalKey != null && savedInstanceState == null) {
            startActivity(VerticalFeedActivity.intent(this, verticalKey))
        }
        if (deepLink != null) {
            startUri = deepLink.route
        } else if (uri != null) {
            val strUri = uri.toString().replaceFirst("rss:", "https:")
            val encodedUri = Base64.getEncoder().encodeToString(strUri.toByteArray())
            if (encodedUri != null && encodedUri.isNotEmpty()) {
                if (strUri.startsWith("stadius:")) {
                    val path = strUri!!.split(":")
                    if (strUri.startsWith("stadius:episode")) {
                        startUri = "episode/${path[2]}"
                    } else if (strUri.startsWith("stadius:segment")) {
                        startUri = "segment/${path[2]}"
                    } else if (strUri.startsWith("stadius:release")) {
                        startUri = "release/${path[2]}"
                    } else if (strUri.startsWith("stadius:track")) {
                        startUri = "track/${path[2]}"
                    } else if (strUri.startsWith("stadius:show")) {
                        startUri = "show/${path[2]}"
                    }
                }
            }
        }
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        val nightMode = when (this.resources?.configuration?.uiMode?.and(Configuration.UI_MODE_NIGHT_MASK)) {
            Configuration.UI_MODE_NIGHT_YES -> true
            Configuration.UI_MODE_NIGHT_NO -> false
            Configuration.UI_MODE_NIGHT_UNDEFINED -> false
            else -> false
        }
        playerViewModel.loadState(this)
        loginViewModel = LoginViewModel(application = application)
        // Activate the enabled plugins (built in and installed apps), which
        // register the services everything else loads content from.
        PluginManager.start(this)
        // Starts Google Cast early (Space Play only) so a session left on a TV is picked up again.
        Cast.controller(this)
        settingsViewModel = settingsViewModel ?: SettingsViewModel(application = application)
        launchServiceSignIn = { id ->
            settingsViewModel?.signInIntent(id)?.let { intent ->
                signingInServiceId = id
                serviceSignInLauncher.launch(intent)
            }
        }
        setContent {
            StadiusTheme(
                defaultDarkTheme = isSystemInDarkTheme(),
                themeViewModel = themeViewModel
            ) {
                LaunchedEffect(themeViewModel) {
                    themeViewModel.loadTheme(this@MainActivity)
                }
                // A surface container using the 'background' color from the theme
                Surface(color = getBackgroundColor()) {
                    val navController = rememberNavController()
                    globalNavController = navController
                    StadiusApp(navController = navController)
                    // A finished video upload opens the new video's page,
                    // when the app is in the foreground.
                    LaunchedEffect(navController) {
                        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                            VideoUploads.uploaded.collect { route -> navController.navigate(route) }
                        }
                    }
                    navController.addOnDestinationChangedListener { _, destination, _ ->
                        if (startUri != null) {
                            var uri = startUri
                            startUri = null
                            navController.navigate(uri!!)
                            startUri = null
                        }
                    }
                }
            }
        }
    }
}
val url = "https://open.stadius.se"
val testFeedUrl = "https://spacious.neocities.org/stadius/feed.xml"
val testEpisodeId = "stadius:episode:1"
val testEnclosureUrl = "https://spacious.neocities.org/stadius/episode1.json"
val testShowUrl = "https://open.stadius.se/show/" + Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
val testEpisodeUrl = "https://open.stadius.se/show/" + Base64.getEncoder().encodeToString(testFeedUrl.toByteArray()) + "/episode/" + testEpisodeId
val testStoryletUrl = "https://spacious.neocities.org/stadius/feed.xml"


var paletteViewModel : PaletteViewModel = PaletteViewModel()
var episodeDetailsViewModel = EpisodeDetailsViewModel()
var bookDetailsViewModel = BookDetailsViewModel()
var playlistViewModel = PlaylistViewModel()
var showDetailsViewModel = ShowDetailsViewModel()
var storyletViewModel = StoryletViewModel()
var browseViewModel = BrowseViewModel()
var hubViewModel = BrowseViewModel()
var hubSectionsViewModel = HubSectionsViewModel()
var enclosureViewModel = EnclosureViewModel()
val searchViewModel = SearchViewModel()
val libraryViewModel = LibraryViewModel()
val categoryDetailsViewModel = CategoryDetailsViewModel()
val playerViewModel = PlayerViewModel()
val segmentDetailsViewModel = SegmentDetailsViewModel()
val trackDetailsViewModel = TrackDetailsViewModel()
val releaseDetailsViewModel = ReleaseDetailsViewModel()
val publisherDetailsViewModel = PublisherDetailsViewModel()
var loginViewModel : LoginViewModel? = null
var settingsViewModel : SettingsViewModel? = null
// Set in MainActivity.onCreate; lets Composables (which aren't Activities)
// launch a service's sign-in activity (by service id) through
// MainActivity's ActivityResultLauncher.
var launchServiceSignIn : ((String) -> Unit)? = null
private const val KEY_SIGNING_IN_SERVICE_ID = "signing_in_service_id"

// The bottom navigation tabs' routes (and Venflow's start view): these show the settings cog on top.
private val tabRoutes = setOf(
    CONCERTS_ROUTE,
    NavigationItem.Home.route,
    NavigationItem.Search.route,
    NavigationItem.Channels.route,
    NavigationItem.Library.route
)


@ExperimentalCoilApi
@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StadiusApp(
    navController: NavHostController
) {
    val context = LocalContext.current

    // No registered service has a Stadius account (login()/register() are
    // no-ops), so the old splash/login gate would strand every
    // fresh install on a form that can never succeed. Go straight to the
    // main content instead. Signing in to each service is optional and done
    // from Settings.
    val isShowingPlayer by playerViewModel.isShowingPlayer.observeAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    Scaffold(
        topBar = {
            // Only the tabs have a bar on top (the Cast button and the settings cog); searching
            // is the Search tab.
            val route = navBackStackEntry?.destination?.route
            if (route in tabRoutes && isShowingPlayer != true) {
                SettingsCogBar(onClick = { navController.navigate("settings") })
            }
        },
        bottomBar = {
            // targetSdk 36 enforces edge-to-edge, so the system navigation
            // bar area is no longer reserved automatically - pad for it
            // explicitly or this bar renders underneath/behind it.
            Column(modifier = Modifier.navigationBarsPadding()) {
                Box(modifier = Modifier.padding(13.dp)) {
                    MiniStoryletPlayerScreen(navController, storyletViewModel)
                }
                // The audio player's bar, just above the tab bar on every view (like Spotify's).
                MiniPlayerScreen(
                    navController,
                    playerViewModel,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
                // What plays on a Chromecast (Space Play only), over the tabs.
                Cast.controller(context)?.let { cast ->
                    Box(modifier = Modifier.padding(horizontal = 13.dp)) {
                        cast.MiniController()
                    }
                }
                // Venflow has no tabs: it is its concerts.
                if (!BuildConfig.IS_VENFLOW) BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (BuildConfig.IS_VENFLOW) CONCERTS_ROUTE else NavigationItem.Search.route,
            modifier = Modifier
//                .background(backgroundColor)
                .fillMaxSize(1f)
                .padding(innerPadding)
        ) {
            composable(
                "view/?uri={uri}&q={q}",
                arguments = listOf(
                    navArgument("uri") { defaultValue = Base64.getEncoder().encodeToString("stadius:view:start".toByteArray()) },
                    navArgument("q") { defaultValue = "" }
                )
            ) {
                navBackStackEntry ->
                val encodedUri = navBackStackEntry.arguments?.getString("uri")
                val q = navBackStackEntry.arguments?.getString("q")
                val decodedUri = Base64.getDecoder().decode(encodedUri).toString(
                    charset("UTF-8")
                )

                browseViewModel.load(context, decodedUri, q!!)
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                BrowseScreen(navController, browseViewModel)
            }
            composable(
                "search",
            ) {
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                SearchScreen(navController, searchViewModel)
            }
            composable(
                "home",
            ) {
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                HomeScreen(navController)
            }
            composable(
                "discover",
            ) {
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                DiscoverScreen(navController)
            }
            composable(CONCERTS_ROUTE) { ConcertsScreen(navController) }
            composable(CONCERT_ROUTE) { navBackStackEntry ->
                ConcertScreen(navController, navBackStackEntry.arguments?.getString("key").orEmpty())
            }
            composable("channels") {
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                ChannelsScreen(navController)
            }
            composable(CHANNEL_SCHEDULE_ROUTE) { navBackStackEntry ->
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                ChannelScheduleScreen(navController, navBackStackEntry.arguments?.getString("key").orEmpty())
            }
            composable(
                "create_playlist",
            ) {
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                NewPlaylistScreen(navController)
            }
            composable(
                "upload_video?show={show}",
                arguments = listOf(navArgument("show") { defaultValue = "" })
            ) { navBackStackEntry ->
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                UploadVideoScreen(navController, navBackStackEntry.arguments?.getString("show")?.takeIf { it.isNotBlank() })
            }
            composable(START_LIVESTREAM_ROUTE) {
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                StartLivestreamScreen(navController)
            }
            composable(MANAGE_CONTENT_ROUTE) {
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                ManageContentScreen(navController)
            }
            composable(MANAGE_CHANNELS_ROUTE) {
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                ManageChannelsScreen(navController)
            }
            composable(
                "edit_channel?id={id}",
                arguments = listOf(navArgument("id") { defaultValue = "" })
            ) { navBackStackEntry ->
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                EditChannelScreen(navController, navBackStackEntry.arguments?.getString("id")?.takeIf { it.isNotBlank() })
            }
            composable("channel_broadcasts/{id}") { navBackStackEntry ->
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                ChannelBroadcastsScreen(navController, navBackStackEntry.arguments?.getString("id").orEmpty())
            }
            composable(
                "edit_vertical?id={id}",
                arguments = listOf(navArgument("id") { defaultValue = "" })
            ) { navBackStackEntry ->
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                EditVerticalScreen(navController, navBackStackEntry.arguments?.getString("id")?.takeIf { it.isNotBlank() })
            }
            composable("manage_show/{id}") { navBackStackEntry ->
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                ManageShowScreen(navController, navBackStackEntry.arguments?.getString("id").orEmpty())
            }
            composable(
                "edit_content/{type}?id={id}&show={show}",
                arguments = listOf(
                    navArgument("id") { defaultValue = "" },
                    navArgument("show") { defaultValue = "" }
                )
            ) { navBackStackEntry ->
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                EditContentScreen(
                    navController,
                    navBackStackEntry.arguments?.getString("type").orEmpty(),
                    navBackStackEntry.arguments?.getString("id")?.takeIf { it.isNotBlank() },
                    navBackStackEntry.arguments?.getString("show")?.takeIf { it.isNotBlank() }
                )
            }
            composable(
                "create_hub",
            ) {
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                NewHubScreen(navController)
            }
            composable(
                "hub/{id}",
            ) { navBackStackEntry ->
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()

                val id = navBackStackEntry.arguments?.getString("id")!!

                LaunchedEffect(id) {
                    hubViewModel.loadOwnHub(context, id)
                }
                BrowseScreen(navController, hubViewModel)
            }
            composable(
                "hub/{id}/sections",
            ) { navBackStackEntry ->
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()

                val id = navBackStackEntry.arguments?.getString("id")!!

                LaunchedEffect(id) {
                    hubSectionsViewModel.load(context, id)
                }
                HubSectionsScreen(navController, hubSectionsViewModel)
            }
            composable(
                "library",
            ) {
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                libraryViewModel.loadLibrary("", LocalContext.current)
                LibraryScreen(navController, libraryViewModel)
            }
            composable(
                "podcast/{url}",
                arguments = listOf(
                    navArgument("url") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    }
                )
            ) { navBackStackEntry ->
                val url = Base64.getDecoder().decode(
                    navBackStackEntry.arguments?.getString("url")
                ).toString(charset("UTF-8"))
                showDetailsViewModel.loadPodcastByFeedUrl(url, LocalContext.current)
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                ShowDetailsScreen(
                    navController,
                    showDetailsViewModel
                )
            }
            composable(
                "publisher/{id}",
                arguments = listOf(
                    navArgument("id") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    }
                )
            ) { navBackStackEntry ->
                val id = navBackStackEntry.arguments?.getString("id")
                publisherDetailsViewModel.loadPublisher(id!!, context)
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                PublisherDetailsScreen(
                    navController,
                    publisherDetailsViewModel
                )
            }
            composable(
                "show/{id}",
                arguments = listOf(
                    navArgument("id") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    }
                )
            ) { navBackStackEntry ->
                val id = navBackStackEntry.arguments?.getString("id")
                Log.v("showId", id!!)
                showDetailsViewModel.loadShowById(id, false, context)
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                ShowDetailsScreen(
                    navController,
                    showDetailsViewModel
                )
            }
            composable(
                "release/{id}",
                arguments = listOf(
                    navArgument("id") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    }
                )
            ) { navBackStackEntry ->
                val id = navBackStackEntry.arguments?.getString("id")
                releaseDetailsViewModel.loadReleaseById(id!!, false, context)
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                ReleaseDetailsScreen(
                    navController,
                    releaseDetailsViewModel
                )
            }
            composable(
                "track/{id}",
                arguments = listOf(
                    navArgument("id") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    }
                )
            ) { navBackStackEntry ->
                val id = navBackStackEntry.arguments?.getString("id")
                trackDetailsViewModel.loadTrackById(id!!, false, context)
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                TrackDetailsScreen(
                    navController,
                    trackDetailsViewModel
                )
            }
            composable(
                "category/{id}",
                arguments = listOf(
                    navArgument("id") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    }
                )
            ) { navBackStackEntry ->
                val id = navBackStackEntry.arguments?.getString("id")
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                LaunchedEffect(id) {
                    if (id != null) {
                        categoryDetailsViewModel.loadCategory(id, context)
                    }
                }
                CategoryDetailsScreen(
                    navController,
                    categoryDetailsViewModel
                )
            }
            composable(
                "enclosure/{url}",
                arguments = listOf(
                    navArgument("url") {
                        defaultValue =
                            Base64.getEncoder().encodeToString(testEnclosureUrl.toByteArray())
                    }
                )
            ) { navBackStackEntry ->
                val url = Base64.getDecoder().decode(
                    navBackStackEntry.arguments?.getString("url")
                ).toString(
                    charset("UTF-8")
                )
                enclosureViewModel.loadUrl(url)
                playerViewModel.showMiniPlayer()
                storyletViewModel.hideMiniPlayer()
                EnclosureScreen(
                    navController = navController,
                    model = enclosureViewModel
                )
            }
            composable(
                "podcast/{url}/episode/{id}",
                arguments = listOf(
                    navArgument("url") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    },
                    navArgument("id") {
                        defaultValue = java.util.Base64.getEncoder()
                            .encodeToString(testEpisodeId.toByteArray())
                    }
                )
            ) {

                navBackStackEntry ->
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                val url = Base64.getDecoder().decode(
                    navBackStackEntry.arguments?.getString("url")
                ).toString(
                    charset("UTF-8")
                )
                val episodeId = Base64.getDecoder().decode(
                    navBackStackEntry.arguments?.getString("id")!!
                ).toString(
                    charset("UTF-8")
                )
                Log.i("T", url)
                Log.i("T", episodeId)
                val context = LocalContext.current
                LaunchedEffect(url) {
                    episodeDetailsViewModel.loadPodcastEpisodeByFeedUrl(url, episodeId, context)
                }
                EpisodeDetailsScreen(
                    navController = navController,
                    model = episodeDetailsViewModel,
                    playerViewModel = playerViewModel
                )
            }

            composable(
                "episode/{id}",
                arguments = listOf(
                    navArgument("id") {
                        defaultValue = "MsiLyzJVE5DnlpUtEPjfyhT"
                    }
                )
            ) { navBackStackEntry ->
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()

                val id = navBackStackEntry.arguments?.getString("id")!!

                Log.i("T", url)
                Log.i("T", id)
                LaunchedEffect(url) {
                    episodeDetailsViewModel.loadEpisodeById(id, context)
                }
                EpisodeDetailsScreen(
                    navController = navController,
                    model = episodeDetailsViewModel,
                    playerViewModel = playerViewModel
                )
            }
            composable(
                "segment/{id}",
                arguments = listOf(
                    navArgument("id") {
                        defaultValue = ""
                    }
                )
            ) { navBackStackEntry ->
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()

                val id = navBackStackEntry.arguments?.getString("id")!!

                Log.i("T", id)
                Log.i("T", id)
                LaunchedEffect(url) {
                    segmentDetailsViewModel.loadSegmentById(id, false, context)
                }
                SegmentDetailsScreen(
                    navController = navController,
                    model = segmentDetailsViewModel,
                    playerViewModel = playerViewModel
                )
            }
            composable(
                "book/{id}",
                arguments = listOf(
                    navArgument("id") {
                        defaultValue = "MsiLyzJVE5DnlpUtEPjfyhT"
                    }
                )
            ) { navBackStackEntry ->
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()

                val id = navBackStackEntry.arguments?.getString("id")!!

                Log.i("T", url)
                Log.i("T", id)
                LaunchedEffect(url) {
                    bookDetailsViewModel.loadBookById(id, false, context)
                }
                BookDetailsScreen(
                    navController = navController,
                    model = bookDetailsViewModel,
                    playerViewModel = playerViewModel
                )
            }
            composable(
                "playlist/{id}",
                arguments = listOf(
                )
            ) { navBackStackEntry ->
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()

                val id = navBackStackEntry.arguments?.getString("id")!!

                Log.i("T", url)
                Log.i("T", id)
                LaunchedEffect(url) {
                    playlistViewModel.loadPlaylistById(id, context)
                }
                PlaylistScreen(
                    navController = navController,
                    model = playlistViewModel,
                    playerViewModel = playerViewModel
                )
            }
            // Deep links: /service/<provider>/<type>/<id>, see DeepLink.
            composable(
                "service/{provider}/show/{id}",
            ) { navBackStackEntry ->
                val provider = navBackStackEntry.arguments?.getString("provider")!!
                val id = navBackStackEntry.arguments?.getString("id")!!
                showDetailsViewModel.loadShowById(id, false, context, provider)
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                ShowDetailsScreen(
                    navController,
                    showDetailsViewModel
                )
            }
            composable(
                "service/{provider}/season/{id}",
            ) { navBackStackEntry ->
                val provider = navBackStackEntry.arguments?.getString("provider")!!
                val id = navBackStackEntry.arguments?.getString("id")!!
                LaunchedEffect(provider, id) {
                    showDetailsViewModel.loadShowBySeasonId(id, context, provider)
                }
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                ShowDetailsScreen(
                    navController,
                    showDetailsViewModel
                )
            }
            composable(
                "service/{provider}/episode/{id}",
            ) { navBackStackEntry ->
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                val provider = navBackStackEntry.arguments?.getString("provider")!!
                val id = navBackStackEntry.arguments?.getString("id")!!
                LaunchedEffect(provider, id) {
                    episodeDetailsViewModel.loadEpisodeById(id, context, provider)
                }
                EpisodeDetailsScreen(
                    navController = navController,
                    model = episodeDetailsViewModel,
                    playerViewModel = playerViewModel
                )
            }
            composable(
                "settings",
            ) {
                playerViewModel.showMiniPlayer()
                storyletViewModel.showMiniPlayer()
                SettingsScreen(
                    navController = navController,
                    model = settingsViewModel!!
                )
            }
            composable(
                "storylet/{url}",
                arguments = listOf(
                    navArgument("url") {
                        defaultValue =
                            Base64.getEncoder().encodeToString(testStoryletUrl.toByteArray())
                    }
                ),
            ) { navBackStackEntry ->
                var url = Base64.getDecoder().decode(
                    navBackStackEntry.arguments?.getString("url")!!
                ).toString(
                    charset("UTF-8")
                )
                var context = LocalContext.current
                storyletViewModel.loadStorylet(url, 0, context)
                storyletViewModel.hideMiniPlayer()
                playerViewModel.hideMiniPlayer()
                StoryletScreen(
                    navController = navController,
                    model = storyletViewModel
                )
            }
        }

        if (isShowingPlayer!!) {
            PlayerScreen(
                navController = navController,
                onDismissRequest = { playerViewModel.closePlayer() },
                model = playerViewModel
            )
        }

    }
}