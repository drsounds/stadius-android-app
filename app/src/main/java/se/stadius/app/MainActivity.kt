package se.stadius.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.SearchView
import java.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.models.Episode
import se.stadius.app.ui.EpisodeDetailsView
import se.stadius.app.ui.ShowDetailsView
import se.stadius.app.ui.screen.*
import se.stadius.app.ui.theme.StadiusTheme
import se.stadius.app.ui.views.MiniPlayerView
import se.stadius.app.ui.views.PlayerView
import se.stadius.app.ui.views.StoryletView

var globalNavController : NavController? = null

class MainActivity : ComponentActivity() {
    @ExperimentalComposeUiApi
    @ExperimentalAnimationApi
    @ExperimentalPagerApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var intent = getIntent()
        val uri: Uri? = intent.data
        var startUri : String? = null
        if (uri != null) {
            val strUri = uri.toString().replaceFirst("rss:", "https:")
            val encodedUri = Base64.getEncoder().encodeToString(strUri.toByteArray())
            if (encodedUri != null){
                startUri = "show/${encodedUri}";
            }
        }
        setContent {
            StadiusTheme {
                var bColor by remember { mutableStateOf(Color.Transparent) }
                val animatedBackgroundColor by animateColorAsState(bColor)
                AppState.backgroundColor.observe(LocalLifecycleOwner.current) {
                    color -> bColor = color
                        Log.v("T", bColor.value.toString())
                }
                // A surface container using the 'background' color from the theme
                Surface(color = animatedBackgroundColor) {
                    val navController = rememberNavController()
                    globalNavController = navController
                    StadiusApp(navController = navController, animatedBackgroundColor)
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

var episodeDetailsViewModel = EpisodeDetailsViewModel()
var showDetailsViewModel = ShowDetailsViewModel()
var storyletViewModel = StoryletViewModel()
var browseViewModel = BrowseViewModel()
var enclosureViewModel = EnclosureViewModel()
val searchViewModel = SearchViewModel()
val libraryViewModel = LibraryViewModel()
val playerViewModel = PlayerViewModel()

@ExperimentalComposeUiApi
@ExperimentalAnimationApi
@ExperimentalPagerApi
@Composable
fun StadiusApp(navController: NavHostController, backgroundColor: Color) {

    Scaffold(
        bottomBar = {
            Column {
                if (playerViewModel.track != null) {
                    Box(modifier = Modifier.padding(13.dp)) {
                        MiniPlayerView(navController, playerViewModel)
                    }
                }
                BottomNavigationBar(navController)
            }
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = "browse",
            modifier = Modifier
                .background(backgroundColor)
                .fillMaxSize(1f)
        ) {
            composable(
                "browse",
            ) {
                browseViewModel.load()
                BrowseScreen(navController, browseViewModel)
            }
            composable(
                "search",
            ) {
                searchViewModel.load()
                SearchScreen(navController, searchViewModel)
            }
            composable(
                "library",
            ) {
                libraryViewModel.load()
                LibraryScreen(navController, libraryViewModel)
            }
            composable(
                "show/{url}",
                arguments = listOf(
                    navArgument("url") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    }
                )
            ) { navBackStackEntry ->
                var url = Base64.getDecoder().decode(
                    navBackStackEntry.arguments?.getString("url")
                ).toString(charset("UTF-8"))
                showDetailsViewModel.loadURL(url, LocalContext.current)
                ShowDetailsScreen(
                    navController,
                    showDetailsViewModel = showDetailsViewModel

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
                EnclosureScreen(
                    navController = navController,
                    enclosureViewModel = enclosureViewModel
                )
            }
            composable(
                "show/{url}/episode/{id}",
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
                val context = LocalContext.current
                LaunchedEffect(url) {
                    episodeDetailsViewModel.loadEpisode(url, episodeId, context)
                }
                EpisodeDetailsScreen(
                    navController = navController,
                    episodeDetailsViewModel = episodeDetailsViewModel,
                    playerViewModel = playerViewModel
                )
            }
            composable(
                "player"
            ) {
                PlayerView(navController, playerViewModel)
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
                storyletViewModel.loadStorylet(url)
                StoryletScreen(
                    navController = navController,
                    storyletViewModel = storyletViewModel
                )
            }
        }
    }
}
@Composable
fun Greeting(name: String) {
    Text(text = "Hello $name!")
}