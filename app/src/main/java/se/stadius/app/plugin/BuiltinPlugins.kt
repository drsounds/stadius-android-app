package se.stadius.app.plugin

import se.stadius.app.BuildConfig
import se.stadius.app.service.SpacifyStadiusService
import se.stadius.app.service.YouTubeStadiusService
import se.stadius.app.service.firestore.FirebaseStadiusService
import se.stadius.app.service.firestore.FirestorePlaylistStadiusService
import se.stadius.app.service.local.LocalLibraryStadiusService
import se.stadius.app.service.web.WebSkyloftService

/**
 * The plugins compiled into the app, in activation order - per product
 * flavor (see app/build.gradle):
 *
 *  - Stadius: YouTube, with playlists and hubs in Firebase.
 *  - Space Play: Spacify's CMS, with the library and playlists on the
 *    device. It never touches Firebase (it has no Firebase project), so the
 *    Firestore plugins aren't registered there.
 *  - Venflow: as Space Play; its concerts come straight from SpacifyApi.
 */
object BuiltinPlugins {
    fun create(): List<Plugin> =
        if (BuildConfig.CONTENT_SERVICE_ID == SpacifyStadiusService.ID) {
            listOf(
                SpacifyPlugin(),
                LocalLibraryPlugin(),
                WebSkyloftPlugin()
            )
        } else {
            listOf(
                YouTubePlugin(),
                LocalLibraryPlugin(),
                FirestorePlaylistPlugin(),
                FirestoreHubPlugin(),
                WebSkyloftPlugin()
            )
        }
}

/** Spacify: shows, episodes and videos from db.spacify.se, played from Mux - see SpacifyStadiusService. */
class SpacifyPlugin : Plugin {
    override val id = "spacify"
    override val name = "Spacify"
    override val source = PluginSource.BUILTIN

    override fun onActivate(context: PluginContext) {
        context.registerService(SpacifyStadiusService(context.context))
    }
}

/** YouTube: shows and browsing, see YouTubeStadiusService. */
class YouTubePlugin : Plugin {
    override val id = "youtube"
    override val name = "YouTube"
    override val source = PluginSource.BUILTIN

    override fun onActivate(context: PluginContext) {
        // Its deep link provider (YouTubeServiceProvider) is always
        // registered, so YouTube links keep parsing while it's disabled.
        context.registerService(YouTubeStadiusService(context.context))
    }
}

/**
 * The user's library on the device. Registers one [Concept] per feature
 * domain - the library itself and, separately, playlists - rather than
 * contributing everything directly (see the Concepts & Features section of
 * the README).
 */
class LocalLibraryPlugin : Plugin {
    override val id = "local"
    override val name = "Library"
    override val source = PluginSource.BUILTIN

    override fun onActivate(context: PluginContext) {
        context.registerConcept(LibraryConcept())
        context.registerConcept(PlaylistConcept())
    }
}

/** Registers [LocalLibraryStadiusService] - the library and watch history capabilities. */
class LibraryConcept : Concept {
    override val id = "library"
    override val name = "Library"

    override fun onActivate(context: PluginContext) {
        context.registerService(LocalLibraryStadiusService(context.context))
    }
}

/**
 * Cloud playlists: registers [FirestorePlaylistStadiusService], the default
 * playlist backend (see StadiusServices.DEFAULT_PLAYLIST_ID) - a signed-in
 * user's playlists synced through Firestore rather than kept only on this
 * device. Separate from [LocalLibraryPlugin]'s [PlaylistConcept] (on-device
 * playlists), which stays registered as the fallback [PlaylistStadiusService]
 * when this one is disabled.
 */
class FirestorePlaylistPlugin : Plugin {
    override val id = "firestore-playlists"
    override val name = "Cloud Playlists"
    override val source = PluginSource.BUILTIN

    override fun onActivate(context: PluginContext) {
        context.registerService(FirestorePlaylistStadiusService(context.context))
    }
}

/**
 * Cloud hubs: registers [FirebaseStadiusService], the default owner of the
 * signed-in user's own hubs (see StadiusServices.DEFAULT_HUB_ID) - a
 * Firestore-backed [se.stadius.app.service.BrowseStadiusService] alongside
 * [FirestorePlaylistPlugin]'s playlists, letting a user create, edit and
 * delete their own hubs the same way they do playlists.
 */
class FirestoreHubPlugin : Plugin {
    override val id = "firestore-hubs"
    override val name = "Cloud Hubs"
    override val source = PluginSource.BUILTIN

    override fun onActivate(context: PluginContext) {
        context.registerService(FirebaseStadiusService(context.context))
    }
}

/**
 * Generic web links: registers [WebSkyloftService], the default resolver a
 * playlist row (or anything else that stores a portable content reference)
 * falls back to when the link isn't one any other registered service's
 * [se.stadius.app.deeplink.ServiceProvider] claims - see
 * [se.stadius.app.service.PlaylistEntryResolver].
 */
class WebSkyloftPlugin : Plugin {
    override val id = "web"
    override val name = "Web Links"
    override val source = PluginSource.BUILTIN

    override fun onActivate(context: PluginContext) {
        context.registerService(WebSkyloftService(context.context))
    }
}
