package se.stadius.plugin.sdk

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import se.stadius.plugin.sdk.StadiusPluginContract.METHOD_GET_CURRENT_USER
import se.stadius.plugin.sdk.StadiusPluginContract.METHOD_GET_EPISODE
import se.stadius.plugin.sdk.StadiusPluginContract.METHOD_GET_HUB
import se.stadius.plugin.sdk.StadiusPluginContract.METHOD_GET_SEASON
import se.stadius.plugin.sdk.StadiusPluginContract.METHOD_GET_SHOW
import se.stadius.plugin.sdk.StadiusPluginContract.METHOD_LOGIN
import se.stadius.plugin.sdk.StadiusPluginContract.METHOD_LOGOUT
import se.stadius.plugin.sdk.StadiusPluginContract.METHOD_SEARCH

/** Routes an IStadiusPlugin.call to the plugin service function it names. */
internal object PluginCallDispatcher {
    suspend fun dispatch(service: PluginService, method: String, args: JsonObject, gson: Gson): JsonElement {
        fun string(name: String): String =
            args.get(name)?.takeUnless { it.isJsonNull }?.asString
                ?: throw IllegalArgumentException("Missing argument $name")
        fun optionalString(name: String): String? =
            args.get(name)?.takeUnless { it.isJsonNull }?.asString

        val result: Any? = when (method) {
            METHOD_LOGIN -> service.login(string("username"), string("password"))
            METHOD_LOGOUT -> service.logout().let { null }
            METHOD_GET_CURRENT_USER -> service.getCurrentUser()
            METHOD_GET_SHOW -> service.requireShows().getShow(string("id"))
            METHOD_GET_SEASON -> service.requireShows().getSeason(string("id"))
            METHOD_GET_EPISODE -> service.requireShows().getEpisode(string("id"))
            METHOD_GET_HUB -> service.requireBrowse().getHub(string("id"))
            METHOD_SEARCH -> service.requireBrowse().search(string("q"), optionalString("type"))
            else -> throw IllegalArgumentException("Unknown method $method")
        }
        return when (result) {
            null -> JsonNull.INSTANCE
            is Boolean -> JsonPrimitive(result)
            else -> gson.toJsonTree(result)
        }
    }

    private fun PluginService.requireShows(): PluginShowService =
        this as? PluginShowService ?: throw IllegalArgumentException("$id doesn't provide shows")

    private fun PluginService.requireBrowse(): PluginBrowseService =
        this as? PluginBrowseService ?: throw IllegalArgumentException("$id doesn't provide browsing")
}
