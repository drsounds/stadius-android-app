package se.stadius.app.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import java.util.*

fun navigateStadiusUri(
    navController: NavController,
    uri : String,
    context : Context,
    q : String = ""
) {
    if (uri.startsWith("rss:")) {
        val rssHttp = uri.replaceFirst("rss:", "https:")
        val navUri = Base64.getEncoder().encodeToString(rssHttp.toByteArray())
        navController.navigate(navUri)
    } else if (uri.startsWith("stadius:")) {
        val parts = uri.split(':')
        if (parts[1] == "search") {
            val query = uri.replaceFirst("stadius:search:", "")
            navController.navigate("view/?uri=" + Base64.getEncoder().encodeToString("search".toByteArray()) + "&q=$query")
        } else if (parts[1] == "view") {
            val encodedUri = Base64.getEncoder().encodeToString(uri.replaceFirst("stadius:", "").toByteArray())
            navController.navigate("view/?uri=$encodedUri&q=$q")
        } else if (parts[1] == "show") {
            val showId = parts[2]
            if (parts.count() > 3) {
                val subId = parts[4]
                val subsystemId = parts[3]
                if (subsystemId == "episode") {
                    navController.navigate("show/${showId}/$subsystemId/$subId")
                }
            } else {
                navController.navigate("show/${showId}")
            }
        } else if (parts[1] == "episode") {
            if (parts.count() > 2) {
                val encodedEpisodeId = parts[2]
                val decodedEpisodePair = Base64.getDecoder().decode(encodedEpisodeId).toString(charset("UTF-8")).split(':')
                val encodedFeedUrl = decodedEpisodePair[0]
                val encodedEpisodeGuid = decodedEpisodePair[1]

                navController.navigate("show/${encodedFeedUrl}/episode/$encodedEpisodeGuid")
            }
        }
    } else {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        context.startActivity(intent)
    }
}