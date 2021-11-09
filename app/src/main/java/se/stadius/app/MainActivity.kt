package se.stadius.app

import android.os.Bundle
import java.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.models.Episode
import se.stadius.app.ui.EpisodeDetailsView
import se.stadius.app.ui.ShowDetailsView
import se.stadius.app.ui.screen.*
import se.stadius.app.ui.theme.StadiusTheme
import se.stadius.app.ui.views.BrowseViewModel
import se.stadius.app.ui.views.StoryletView

class MainActivity : ComponentActivity() {
    @ExperimentalAnimationApi
    @ExperimentalPagerApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StadiusTheme {
                // A surface container using the 'background' color from the theme
                Surface(color = MaterialTheme.colors.background) {
                    val navController = rememberNavController()
                    StadiusApp(navController = navController)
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

@ExperimentalAnimationApi
@ExperimentalPagerApi
@Composable
fun StadiusApp(navController: NavHostController) {
    var episodeDetailsViewModel = EpisodeDetailsViewModel()
    var showDetailsViewModel = ShowDetailsViewModel()
    var storyletViewModel = StoryletViewModel()
    var browseViewModel = BrowseViewModel()
    var enclosureViewModel = EnclosureViewModel()
    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController)
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = "show/{url}"
        ) {
            composable(
                "browse",
                deepLinks = listOf(navDeepLink { uriPattern = "${url}/show/{id}" })
            ) {
                browseViewModel.load()
                BrowseScreen(navController, browseViewModel)
            }
            composable(
                "show/{url}",
                arguments = listOf(
                    navArgument("url") {
                        defaultValue = Base64.getEncoder().encodeToString(testFeedUrl.toByteArray())
                    }
                ),
                deepLinks = listOf(navDeepLink { uriPattern = "${url}/show/{id}" })
            ) { navBackStackEntry ->
                var url = Base64.getDecoder().decode(
                    navBackStackEntry.arguments?.getString("url")
                ).toString(charset("UTF-8"))
                showDetailsViewModel.loadURL(url, LocalContext.current)
                ShowDetailsScreen(
                    navController,
                    showDetailsViewModel = showDetailsViewModel!!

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
                    enclosureViewModel = rnclosureViewModel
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
                ),
                deepLinks = listOf(navDeepLink { uriPattern = "${url}/show/{url}/episode/{id}" })
            ) {

                    navBackStackEntry ->
                if (episodeDetailsViewModel == null) {
                    var url = Base64.getDecoder().decode(
                        navBackStackEntry.arguments?.getString("url")
                    ).toString(
                        charset("UTF-8")
                    )
                    var episodeId = Base64.getDecoder().decode(
                        navBackStackEntry.arguments?.getString("id")!!
                    ).toString(
                        charset("UTF-8")
                    )
                    var context = LocalContext.current
                    episodeDetailsViewModel.loadEpisode(url, episodeId, context)

                }
                EpisodeDetailsScreen(
                    navController = navController,
                    episodeDetailsViewModel = episodeDetailsViewModel!!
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
                deepLinks = listOf(navDeepLink { uriPattern = "${url}/storylet/{url}" })
            ) { navBackStackEntry ->
                var url = Base64.getDecoder().decode(
                    navBackStackEntry.arguments?.getString("url")!!
                ).toString(
                    charset("UTF-8")
                )
                var context = LocalContext.current
                storyletViewModel.loadStorylet(url, context)
                StoryletView(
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