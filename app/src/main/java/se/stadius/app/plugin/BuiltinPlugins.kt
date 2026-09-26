package se.stadius.app.plugin

import se.stadius.app.service.YouTubeStadiusService
import se.stadius.app.service.firestore.FirestorePlaylistStadiusService
import se.stadius.app.service.local.LocalLibraryStadiusService
import se.stadius.app.service.podcastindex.PodcastIndexService
import se.stadius.app.service.rss.RSSFeedStadiusService
import se.stadius.app.service.web.WebSkyloftService

/** The plugins compiled into the app, in activation order. */
object BuiltinPlugins {
    fun create(): List<Plugin> =
        listOf(
            YouTubePlugin(),
            LocalLibraryPlugin(),
            FirestorePlaylistPlugin(),
            WebSkyloftPlugin(),
            RSSFeedPlugin(),
            PodcastIndexPlugin()
        )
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

/**
 * Podcasts by bare RSS feed URL: registers [RSSFeedStadiusService], which
 * parses whatever feed it's pointed at directly - no directory backing it,
 * so a show only has seasons/episodes once its feed URL is already known
 * (see AddRSSFeedActivity). [PodcastIndexPlugin] composes this same service
 * internally to actually load a PodcastIndex-discovered show's content, so
 * this stays registered independently rather than folded into it.
 */
class RSSFeedPlugin : Plugin {
    override val id = "rss"
    override val name = "RSS Feed"
    override val source = PluginSource.BUILTIN

    override fun onActivate(context: PluginContext) {
        context.registerService(RSSFeedStadiusService(context.context))
    }
}

/** Podcast discovery via the PodcastIndex directory: registers [PodcastIndexService]. */
class PodcastIndexPlugin : Plugin {
    override val id = "podcastindex"
    override val name = "PodcastIndex"
    override val source = PluginSource.BUILTIN

    override fun onActivate(context: PluginContext) {
        context.registerService(PodcastIndexService(context.context))
    }
}
