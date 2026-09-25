package se.stadius.app.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import se.stadius.app.deeplink.DeepLink
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.deeplink.ServiceProviders
import java.util.*

fun navigateStadiusUri(
    navController: NavController,
    uri : String,
    context : Context,
    q : String = ""
) {
    // spacify:service:..., https://open.spacify.se/service/... or a link on a
    // provider's own site (e.g. a YouTube video) - open it in the app.
    val deepLink = DeepLinks.parse(uri)
    if (deepLink != null) {
        navController.navigate(deepLink.route)
        return
    }
    if (uri.startsWith("rss:")) {
        val rssHttp = uri.replaceFirst("rss:", "https:")
        val navUri = Base64.getEncoder().encodeToString(rssHttp.toByteArray())
        navController.navigate(navUri)
    } else if (uri.startsWith("stadius:") || uri.startsWith("skyloft:")) {
        val parts = uri.split(':')
        if (parts[1] == "search") {
            val query = uri.replaceFirst("stadius:search:", "")
            navController.navigate("view/?uri=" + Base64.getEncoder().encodeToString("search".toByteArray()) + "&q=$query")
        } else if (parts[1] == "view") {
            val encodedUri = Base64.getEncoder().encodeToString(uri.replaceFirst("stadius:", "").toByteArray())
            navController.navigate("view/?uri=$encodedUri&q=$q")
        } else if (parts[1] == "season") {
            if (parts.count() > 2) {
                val seasonId = parts[2]
                navController.navigate(
                    DeepLink(ServiceProviders.default.id, DeepLinks.TYPE_SEASON, seasonId).route
                )
            }
        } else if (parts[1] == "show") {
            val showId = parts[2]
            navController.navigate("show/${showId}")
        } else if (parts[1] == "podcast") {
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
                val episodeId = parts[2]
                navController.navigate("episode/$episodeId")
            }
        } else if (parts[1] == "book") {
            if (parts.count() > 2) {
                val bookId = parts[2]
                navController.navigate("book/$bookId")
            }
        } else if (parts[1] == "publisher") {
            if (parts.count() > 2) {
                val bookId = parts[2]
                navController.navigate("publisher/$bookId")
            }
        } else if (parts[1] == "category") {
            if (parts.count() > 2) {
                val categoryId = parts[2]
                navController.navigate("category/$categoryId")
            }
        } else if (parts[1] == "library") {
            navController.navigate("library")
        }
    } else if (uri.startsWith("aquatify:")) {
    } else if (uri.startsWith("http:")) {

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        context.startActivity(intent)
    } else {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        context.startActivity(intent)

    }
}