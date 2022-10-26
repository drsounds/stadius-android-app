package se.stadius.app

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import se.stadius.app.features.splash.SplashScreen
import java.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.annotation.ExperimentalCoilApi
import com.facebook.stetho.Stetho
import se.stadius.app.features.account.AccountScreen
import se.stadius.app.features.book.BookDetailsScreen
import se.stadius.app.features.browse.BrowseScreen
import se.stadius.app.features.category.CategoryDetailsScreen
import se.stadius.app.features.enclosure.EnclosureScreen
import se.stadius.app.features.episode.EpisodeDetailsScreen
import se.stadius.app.features.library.LibraryScreen
import se.stadius.app.features.login.LoginMode
import se.stadius.app.features.login.LoginScreen
import se.stadius.app.features.login.LoginViewModel
import se.stadius.app.features.player.MiniPlayerScreen
import se.stadius.app.features.player.PlayerScreen
import se.stadius.app.features.playlist.PlaylistScreen
import se.stadius.app.features.release.ReleaseDetailsScreen
import se.stadius.app.features.search.SearchScreen
import se.stadius.app.features.segment.SegmentDetailsScreen
import se.stadius.app.features.show.ShowDetailsScreen
import se.stadius.app.features.storylet.MiniStoryletPlayerScreen
import se.stadius.app.features.storylet.StoryletScreen
import se.stadius.app.features.theme.ThemeViewModel
import se.stadius.app.features.track.TrackDetailsScreen
import se.stadius.app.service.SkyloftStadiusService
import se.stadius.app.ui.theme.StadiusTheme

fun createStadiusService(context: Context) : SkyloftStadiusService {
    return SkyloftStadiusService(context)
}

var globalNavController : NavController? = null
val themeViewModel : ThemeViewModel = ThemeViewModel()
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var intent = getIntent()
        val uri: Uri? = intent.data
        var startUri : String? = null
        Stetho.initializeWithDefaults(this);
        if (uri != null) {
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
        setContent {
            StadiusTheme(
                defaultDarkTheme = isSystemInDarkTheme(),
                themeViewModel = themeViewModel
            ) {
                LaunchedEffect(themeViewModel) {
                    themeViewModel.loadTheme(this@MainActivity)
                }
                // A surface container using the 'background' color from the theme
                Surface {
                    val navController = rememberNavController()
                    globalNavController = navController
                    StadiusApp(
                        navController = navController,
                        playerViewModel = viewModel()
                    )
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

@ExperimentalCoilApi
@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StadiusApp(
    navController: NavHostController,
    loginViewModel : LoginViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        loginViewModel.loadActiveSession(context)
    }
    val user by loginViewModel.user.observeAsState()
    val accessToken by loginViewModel.accessToken.observeAsState()
    if (accessToken == null) {
        NavHost(
            navController = navController,
            startDestination = /*"episode/{id}",*/"splash",
            modifier = Modifier
//                .background(backgroundColor)
                .fillMaxSize(1f)
        ) {
            composable("splash") {
                SplashScreen(
                    navController
                )
            }
           composable("login") {
               LoginScreen(
                   navController,
                   LoginMode.LOGIN
               )
           }
        }
        return
    }
    Scaffold(
        bottomBar = {
            Column {
                Box(modifier = Modifier.padding(13.dp)) {
                    MiniStoryletPlayerScreen(navController)
                }
                Box(modifier = Modifier.padding(13.dp)) {
                    MiniPlayerScreen(navControllerl)
                }
                BottomNavigationBar(navController)
            }
        }
    ) {
        it ->
        NavHost(
            navController = navController,
            startDestination = /*"episode/{id}",*/ "search",
            modifier = Modifier
//                .background(backgroundColor)
                .fillMaxSize(1f)
        ) {
            composable(
                "view/?uri={uri}&q={q}",
                arguments = listOf(
                    navArgument("uri") { defaultValue = Base64.getEncoder().encodeToString("stadius:view:start".toByteArray()) },
                    navArgument("q") { defaultValue = "" }
                )
            ) {
                navBackStackEntry ->
                var encodedUri = navBackStackEntry.arguments?.getString("uri")
                var q = navBackStackEntry.arguments?.getString("q")
                var decodedUri = Base64.getDecoder().decode(encodedUri).toString(
                    charset("UTF-8")
                )

                BrowseScreen(navController)
            }
            composable(
                "search",
            ) {
                SearchScreen(navController)
            }
            composable(
                "library",
            ) {
              LibraryScreen(navController)
            }
            composable(
                "podcast/{url}",
                arguments = listOf(
                    navArgument("url") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    }
                )
            ) { navBackStackEntry ->
                var url = Base64.getDecoder().decode(
                    navBackStackEntry.arguments?.getString("url")
                ).toString(charset("UTF-8"))

                ShowDetailsScreen(
                    navController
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
                ShowDetailsScreen(
                    navController,
                    id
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

                ReleaseDetailsScreen(
                    navController,
                    id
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

                TrackDetailsScreen(
                    navController,
                    id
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

                CategoryDetailsScreen(
                    navController,
                    id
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
                EnclosureScreen(
                    navController = navController,
                    id = id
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

                EpisodeDetailsScreen(
                    navController = navController,
                    id = id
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

                val id = navBackStackEntry.arguments?.getString("id")!!

                Log.i("T", url)
                Log.i("T", id)

                EpisodeDetailsScreen(
                    navController = navController,
                    id = id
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

                val id = navBackStackEntry.arguments?.getString("id")!!

                Log.i("T", id)
                Log.i("T", id)
                SegmentDetailsScreen(
                    navController = navController,
                    id = id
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

                val id = navBackStackEntry.arguments?.getString("id")!!

                Log.i("T", url)
                Log.i("T", id)
                BookDetailsScreen(
                    navController = navController,
                    id = id
                )
            }
            composable(
                "playlist/{id}",
                arguments = listOf(
                )
            ) { navBackStackEntry ->

                val id = navBackStackEntry.arguments?.getString("id")!!

                Log.i("T", url)
                Log.i("T", id)
                PlaylistScreen(
                    navController = navController,
                    id = id
                )
            }
            composable(
                "account",
            ) { navBackStackEntry ->
                AccountScreen(
                    navController = navController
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
                StoryletScreen(
                    navController = navController,
                    url = url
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