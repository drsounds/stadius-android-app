package se.stadius.app.plugin.remote

import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import se.stadius.plugin.sdk.CallResult
import se.stadius.plugin.sdk.IStadiusPlugin

/** Calls a plugin app's services over its IStadiusPlugin binder. */
class RemotePluginConnection(private val plugin: IStadiusPlugin, private val gson: Gson) {
    /**
     * Calls [method] on the plugin service [serviceId] and parses its result
     * as [type]. Returns null if it returned nothing, failed, or the plugin
     * process is gone - a plugin can never crash the app.
     */
    suspend fun <T> call(serviceId: String, method: String, type: Class<T>, args: Map<String, Any?> = emptyMap()): T? =
        withContext(Dispatchers.IO) {
            try {
                val json = plugin.call(serviceId, method, gson.toJson(args))
                val result = gson.fromJson(json, CallResult::class.java)
                if (result?.error != null) {
                    Log.w("RemotePlugin", "$serviceId.$method failed in the plugin: ${result.error}")
                    null
                } else {
                    result?.result?.takeUnless { it.isJsonNull }?.let { gson.fromJson(it, type) }
                }
            } catch (e: Exception) {
                Log.w("RemotePlugin", "$serviceId.$method failed", e)
                null
            }
        }
}
