package se.stadius.app.plugin.remote

import se.stadius.app.models.*
import se.stadius.app.service.*
import se.stadius.plugin.sdk.PluginAuthMethod
import se.stadius.plugin.sdk.StadiusPluginContract
import se.stadius.plugin.sdk.model.*

/**
 * A service provided by a plugin app, called over Binder. The subclasses
 * pick the capability interfaces the plugin declared for it
 * ([StadiusPluginContract.CAPABILITY_SHOWS], [StadiusPluginContract.CAPABILITY_BROWSE]),
 * so StadiusServices offers it for exactly those.
 */
abstract class RemoteStadiusService(
    private val descriptor: PluginServiceDescriptor,
    private val connection: RemotePluginConnection
) : StadiusService {
    companion object {
        fun create(descriptor: PluginServiceDescriptor, connection: RemotePluginConnection): RemoteStadiusService? {
            val shows = StadiusPluginContract.CAPABILITY_SHOWS in descriptor.capabilities
            val browse = StadiusPluginContract.CAPABILITY_BROWSE in descriptor.capabilities
            return when {
                shows && browse -> RemoteShowBrowseService(descriptor, connection)
                shows -> RemoteShowService(descriptor, connection)
                browse -> RemoteBrowseService(descriptor, connection)
                else -> null
            }
        }
    }

    override val id: String = descriptor.id.lowercase()
    override val name: String = descriptor.name

    override val authMethod: StadiusAuthMethod =
        if (descriptor.authMethod == PluginAuthMethod.PASSWORD.name) StadiusAuthMethod.PASSWORD else StadiusAuthMethod.NONE

    private val mapper = PluginModelMapper(id)

    private suspend fun <T> call(method: String, type: Class<T>, vararg args: Pair<String, Any?>): T? =
        connection.call(descriptor.id, method, type, mapOf(*args))

    // ---------------------------------------------------------------------
    // Account
    // ---------------------------------------------------------------------

    // The session lives in the plugin; there's no token to hand back, so any
    // non-null value means success.
    override suspend fun login(username: String, password: String): String? =
        if (call(StadiusPluginContract.METHOD_LOGIN, Boolean::class.javaObjectType, "username" to username, "password" to password) == true) "" else null

    override suspend fun logout() {
        call(StadiusPluginContract.METHOD_LOGOUT, Any::class.java)
    }

    override suspend fun getCurrentUser(): User? =
        call(StadiusPluginContract.METHOD_GET_CURRENT_USER, PluginUser::class.java)?.let { mapper.mapUser(it) }

    override suspend fun getMe(): User? = getCurrentUser()

    // ---------------------------------------------------------------------
    // Shows (implement ShowStadiusService in subclasses that declare it)
    // ---------------------------------------------------------------------

    suspend fun getShow(id: String, refresh: Boolean): Show? =
        call(StadiusPluginContract.METHOD_GET_SHOW, PluginShow::class.java, "id" to id)?.let { mapper.mapShow(it) }

    suspend fun getSeasonById(id: String): Season? =
        call(StadiusPluginContract.METHOD_GET_SEASON, PluginSeason::class.java, "id" to id)?.let { mapper.mapSeason(it) }

    suspend fun getEpisode(id: String, refresh: Boolean): Episode? =
        call(StadiusPluginContract.METHOD_GET_EPISODE, PluginEpisode::class.java, "id" to id)?.let { mapper.mapEpisode(it) }

    suspend fun getEnclosure(id: String): Enclosure? {
        val episode = getEpisode(id, false) ?: return null
        return episode.enclosure?.also { it.consumable = episode }
    }

    // ---------------------------------------------------------------------
    // Browse (implement BrowseStadiusService in subclasses that declare it)
    // ---------------------------------------------------------------------

    suspend fun getHub(id: String): Hub? =
        call(StadiusPluginContract.METHOD_GET_HUB, PluginHub::class.java, "id" to id)?.let { mapper.mapHub(it) }

    suspend fun search(q: String, type: String?): SearchResult? =
        call(StadiusPluginContract.METHOD_SEARCH, PluginSearchResult::class.java, "q" to q, "type" to type)
            ?.let { mapper.mapSearchResult(it, q) }
}

class RemoteShowService(descriptor: PluginServiceDescriptor, connection: RemotePluginConnection) :
    RemoteStadiusService(descriptor, connection), ShowStadiusService

class RemoteBrowseService(descriptor: PluginServiceDescriptor, connection: RemotePluginConnection) :
    RemoteStadiusService(descriptor, connection), BrowseStadiusService

class RemoteShowBrowseService(descriptor: PluginServiceDescriptor, connection: RemotePluginConnection) :
    RemoteStadiusService(descriptor, connection), ShowStadiusService, BrowseStadiusService
