package se.stadius.app.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import java.util.*

fun navigateStadiusUri(
    navController: NavController,
    uri : String,
    context : Context
) {
    if (uri.startsWith("rss:")) {
        val rssHttp = uri.replaceFirst("rss:", "https:")
        val navUri = Base64.getEncoder().encodeToString(rssHttp.toByteArray())
        navController.navigate(navUri)
    } else if (uri.startsWith("stadius:")) {
        val parts = uri.split(':')
        if (parts[1] == "view") {
            val encodedUri = Base64.getEncoder().encodeToString(uri.toByteArray())
            navController.navigate("view/?uri=$encodedUri")
        }
        if (parts[1] == "show") {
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
        }
    } else {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        context.startActivity(intent)
    }
}