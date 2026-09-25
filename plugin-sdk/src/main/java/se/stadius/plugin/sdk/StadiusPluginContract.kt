package se.stadius.plugin.sdk

/**
 * Constants shared by plugin APKs and the Stadius app.
 *
 * A plugin APK declares an exported service (a [StadiusPluginService]) with
 * an intent filter for [ACTION_PLUGIN]; the app finds it through
 * PackageManager and binds to it.
 */
object StadiusPluginContract {
    /** Intent action a plugin's [StadiusPluginService] must declare. */
    const val ACTION_PLUGIN = "se.stadius.plugin.action.PLUGIN"

    /**
     * Version of the Binder/JSON protocol. Bump it on incompatible changes;
     * the app skips plugins built against a newer version than it knows.
     */
    const val API_VERSION = 1

    /** Capabilities a plugin service can have, see [PluginService]. */
    const val CAPABILITY_SHOWS = "shows"
    const val CAPABILITY_BROWSE = "browse"

    // Methods callable through IStadiusPlugin.call, with their JSON arguments.
    const val METHOD_LOGIN = "login"                 // {username, password} -> Boolean
    const val METHOD_LOGOUT = "logout"               // {} -> null
    const val METHOD_GET_CURRENT_USER = "getCurrentUser" // {} -> PluginUser?
    const val METHOD_GET_SHOW = "getShow"            // {id} -> PluginShow?
    const val METHOD_GET_SEASON = "getSeason"        // {id} -> PluginSeason?
    const val METHOD_GET_EPISODE = "getEpisode"      // {id} -> PluginEpisode?
    const val METHOD_GET_HUB = "getHub"              // {id} -> PluginHub?
    const val METHOD_SEARCH = "search"               // {q, type?} -> PluginSearchResult?
}
