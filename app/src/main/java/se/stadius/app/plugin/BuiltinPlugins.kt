package se.stadius.app.plugin

import se.stadius.app.service.YouTubeStadiusService
import se.stadius.app.service.local.LocalLibraryStadiusService

/** The plugins compiled into the app, in activation order. */
object BuiltinPlugins {
    fun create(): List<Plugin> = listOf(YouTubePlugin(), LocalLibraryPlugin())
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
