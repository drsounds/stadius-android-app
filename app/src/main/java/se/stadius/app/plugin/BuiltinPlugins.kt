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

/** The user's library on the device, see LocalLibraryStadiusService. */
class LocalLibraryPlugin : Plugin {
    override val id = "local"
    override val name = "Library"
    override val source = PluginSource.BUILTIN

    override fun onActivate(context: PluginContext) {
        context.registerService(LocalLibraryStadiusService(context.context))
    }
}
