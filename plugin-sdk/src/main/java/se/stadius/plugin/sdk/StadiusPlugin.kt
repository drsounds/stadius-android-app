package se.stadius.plugin.sdk

import android.content.Context
import se.stadius.plugin.sdk.model.*

/**
 * A Stadius plugin ("app"): the unit of distribution, shipped as its own
 * Android package. When Stadius activates it, [onActivate] registers the
 * services it provides through the [StadiusPluginContext]; the app then
 * offers them next to its built-in ones (see Settings).
 *
 * Expose it to Stadius with a [StadiusPluginService] subclass returning it
 * from [StadiusPluginService.createPlugin].
 */
abstract class StadiusPlugin {
    /** Plugin id, e.g. "sample". */
    abstract val id: String

    /** Human readable name, e.g. "Sample plugin". */
    abstract val name: String

    /** Register everything the plugin provides here. */
    open fun onActivate(context: StadiusPluginContext) {}

    /** Release resources; the plugin's services are no longer called. */
    open fun onDeactivate() {}
}

/** What a [StadiusPlugin] contributes through when activated. */
interface StadiusPluginContext {
    /** The plugin's own Android context. */
    val androidContext: Context

    /** Offers [service] to Stadius. Its id must be unique among the plugin's services. */
    fun registerService(service: PluginService)

    /** Offers [feature]'s nav entries to Stadius' Settings (Quick Links). */
    fun registerFeature(feature: PluginFeature)
}

/**
 * A simple bundle of [PluginNavEntry] links a plugin contributes - shown in
 * Stadius' Settings as tappable "Quick links". Each entry's [PluginNavEntry.uri]
 * is usually one of the plugin's own content links, built the same way
 * Stadius itself would: `"spacify:service:<your service id>:<type>:<id>"`
 * (type is "show", "season" or "episode").
 */
interface PluginFeature {
    /** Stable id, unique among the plugin's features. */
    val id: String

    val name: String

    val navEntries: List<PluginNavEntry> get() = emptyList()
}

enum class PluginAuthMethod {
    /** The service has no accounts. */
    NONE,

    /** Username and password, through [PluginService.login]. */
    PASSWORD
}

/**
 * A back-end a plugin provides. Like Stadius' own services, capabilities are
 * interfaces a service implements - [PluginShowService], [PluginBrowseService]
 * - and one service can implement several.
 */
interface PluginService {
    /** Lower-case id, unique across Stadius (also used in deep links), e.g. "sample". */
    val id: String
    val name: String

    val authMethod: PluginAuthMethod get() = PluginAuthMethod.NONE

    /** For [PluginAuthMethod.PASSWORD]: signs in, returning whether it succeeded. */
    suspend fun login(username: String, password: String): Boolean = false
    suspend fun logout() {}

    /** The signed-in user, or null. */
    suspend fun getCurrentUser(): PluginUser? = null
}

/** Shows, seasons and episodes. */
interface PluginShowService : PluginService {
    suspend fun getShow(id: String): PluginShow?
    suspend fun getSeason(id: String): PluginSeason?
    suspend fun getEpisode(id: String): PluginEpisode?
}

/** Content curation and discovery: browse hubs and search. */
interface PluginBrowseService : PluginService {
    suspend fun getHub(id: String): PluginHub?
    suspend fun search(q: String, type: String?): PluginSearchResult?
}
