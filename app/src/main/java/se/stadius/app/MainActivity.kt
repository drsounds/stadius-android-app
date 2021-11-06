package se.stadius.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import se.stadius.app.ui.screen.BrowseScreen
import se.stadius.app.ui.screen.EpisodeDetailsScreen
import se.stadius.app.ui.screen.ShowDetailsScreen
import se.stadius.app.ui.theme.StadiusTheme

class MainActivity : ComponentActivity() {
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
val url = "https://spacious.neocities.org/stadius/feed.xml#episode=stadius:episode:1"
@Composable
fun StadiusApp(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "show"
    ) {
        composable("show",
            deepLinks = listOf(navDeepLink { uriPattern = "{url}" })
        ) {
            navBackStackEntry ->
            if (url.contains("#episode=")) {
                EpisodeDetailsScreen(url = url)
            } else {
                ShowDetailsScreen(url = url)
            }
        }
    }
}
@Composable
fun Greeting(name: String) {
    Text(text = "Hello $name!")
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    StadiusTheme {
    }
}