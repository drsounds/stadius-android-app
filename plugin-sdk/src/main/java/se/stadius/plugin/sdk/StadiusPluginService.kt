package se.stadius.plugin.sdk

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import kotlinx.coroutines.runBlocking
import se.stadius.plugin.sdk.model.PluginDescriptor
import se.stadius.plugin.sdk.model.PluginServiceDescriptor

/** JSON result of IStadiusPlugin.call: a [result], or an [error] message. */
data class CallResult(val result: JsonElement? = null, val error: String? = null)

/**
 * The Android service through which Stadius reaches a plugin. Subclass it,
 * return your [StadiusPlugin] from [createPlugin], and declare it in the
 * plugin's manifest:
 *
 * ```xml
 * <service android:name=".MyPluginService" android:exported="true">
 *     <intent-filter>
 *         <action android:name="se.stadius.plugin.action.PLUGIN" />
 *     </intent-filter>
 * </service>
 * ```
 *
 * The plugin runs in its own process: Stadius binds to this service while
 * the plugin is enabled and calls its services over Binder.
 */
abstract class StadiusPluginService : Service() {
    private lateinit var plugin: StadiusPlugin
    private val services = linkedMapOf<String, PluginService>()
    private val gson = Gson()

    abstract fun createPlugin(): StadiusPlugin

    /**
     * Packages allowed to call the plugin; by default only the Stadius app
     * (release and debug builds). Return null to allow any caller.
     */
    open val allowedCallerPackages: Set<String>? = setOf("se.stadius.app", "se.stadius.app.debug")

    override fun onCreate() {
        super.onCreate()
        plugin = createPlugin()
        plugin.onActivate(object : StadiusPluginContext {
            override val androidContext: Context get() = this@StadiusPluginService

            override fun registerService(service: PluginService) {
                require(service.id !in services) { "Duplicate plugin service id ${service.id}" }
                services[service.id] = service
            }
        })
    }

    override fun onDestroy() {
        plugin.onDeactivate()
        services.clear()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    private val binder = object : IStadiusPlugin.Stub() {
        override fun getApiVersion(): Int = StadiusPluginContract.API_VERSION

        override fun describe(): String {
            enforceCaller()
            return gson.toJson(
                PluginDescriptor(
                    id = plugin.id,
                    name = plugin.name,
                    apiVersion = StadiusPluginContract.API_VERSION,
                    services = services.values.map { service ->
                        PluginServiceDescriptor(
                            id = service.id,
                            name = service.name,
                            capabilities = capabilitiesOf(service),
                            authMethod = service.authMethod.name
                        )
                    }
                )
            )
        }

        override fun call(serviceId: String?, method: String?, argsJson: String?): String {
            enforceCaller()
            val result = try {
                val service = services[serviceId]
                    ?: throw IllegalArgumentException("Unknown service $serviceId")
                requireNotNull(method) { "No method" }
                val args = argsJson?.let { gson.fromJson(it, JsonObject::class.java) } ?: JsonObject()
                // Binder calls arrive on a binder thread, which may block.
                CallResult(result = runBlocking { PluginCallDispatcher.dispatch(service, method, args, gson) })
            } catch (e: Exception) {
                Log.e("StadiusPlugin", "$serviceId.$method failed", e)
                CallResult(error = e.message ?: e.javaClass.name)
            }
            return gson.toJson(result)
        }
    }

    private fun enforceCaller() {
        val allowed = allowedCallerPackages ?: return
        val callers = packageManager.getPackagesForUid(Binder.getCallingUid()).orEmpty()
        if (callers.none { it in allowed }) {
            throw SecurityException("${callers.joinToString()} may not call this Stadius plugin")
        }
    }
}

internal fun capabilitiesOf(service: PluginService): List<String> = listOfNotNull(
    StadiusPluginContract.CAPABILITY_SHOWS.takeIf { service is PluginShowService },
    StadiusPluginContract.CAPABILITY_BROWSE.takeIf { service is PluginBrowseService }
)
