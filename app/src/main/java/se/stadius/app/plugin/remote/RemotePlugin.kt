package se.stadius.app.plugin.remote

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import se.stadius.app.plugin.Feature
import se.stadius.app.plugin.NavEntry
import se.stadius.app.plugin.Plugin
import se.stadius.app.plugin.PluginContext
import se.stadius.app.plugin.PluginSource
import se.stadius.app.plugin.Registration
import se.stadius.plugin.sdk.IStadiusPlugin
import se.stadius.plugin.sdk.StadiusPluginContract
import se.stadius.plugin.sdk.model.PluginDescriptor
import se.stadius.plugin.sdk.model.PluginFeatureDescriptor
import se.stadius.plugin.sdk.model.PluginNavEntry

private const val TAG = "RemotePlugin"

/** Finds the plugin apps installed on the device. */
object RemotePlugins {
    /**
     * Every exported service declaring [StadiusPluginContract.ACTION_PLUGIN].
     * The app's manifest <queries> this action so they're visible.
     */
    fun discover(context: Context): List<RemotePlugin> {
        val packageManager = context.packageManager
        val intent = Intent(StadiusPluginContract.ACTION_PLUGIN)
        val services = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentServices(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentServices(intent, 0)
        }
        return services
            .mapNotNull { it.serviceInfo }
            .filter { it.exported && it.packageName != context.packageName }
            .map { info ->
                RemotePlugin(
                    appContext = context.applicationContext,
                    component = ComponentName(info.packageName, info.name),
                    name = info.loadLabel(packageManager).toString()
                )
            }
    }
}

/**
 * A plugin shipped as its own Android app. Activating it binds to the app's
 * StadiusPluginService (from the plugin SDK); once connected, each service
 * the plugin describes is registered as a [RemoteStadiusService] that calls
 * it over Binder, and each feature it describes is registered as a
 * [RemoteFeature] (see [se.stadius.app.plugin.NavRegistry]). The plugin
 * runs in its own process: if it dies its services and features are
 * removed until Android reconnects it.
 */
class RemotePlugin(
    private val appContext: Context,
    val component: ComponentName,
    override val name: String
) : Plugin {
    override val id: String = component.flattenToShortString()
    override val source = PluginSource.INSTALLED

    private val gson = Gson()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var connection: ServiceConnection? = null
    private val registrations = mutableListOf<Registration>()

    override fun onActivate(context: PluginContext) {
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                val plugin = IStadiusPlugin.Stub.asInterface(binder) ?: return
                // describe() is a blocking Binder call - keep it off the main thread.
                scope.launch { connect(context, plugin) }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                // The plugin's process died; Android rebinds when it can.
                removeRegistrations()
            }

            override fun onBindingDied(name: ComponentName?) {
                // Android won't reconnect this binding (e.g. the plugin app was
                // updated) - bind again.
                removeRegistrations()
                appContext.unbindService(this)
                bind(this)
            }
        }
        this.connection = connection
        bind(connection)
    }

    private fun bind(connection: ServiceConnection) {
        val intent = Intent(StadiusPluginContract.ACTION_PLUGIN).setComponent(component)
        if (!appContext.bindService(intent, connection, Context.BIND_AUTO_CREATE)) {
            Log.w(TAG, "Couldn't bind to plugin $id")
        }
    }

    private fun connect(context: PluginContext, plugin: IStadiusPlugin) {
        try {
            val apiVersion = plugin.apiVersion
            if (apiVersion > StadiusPluginContract.API_VERSION) {
                Log.w(TAG, "Plugin $id needs plugin API $apiVersion, this app has ${StadiusPluginContract.API_VERSION}")
                return
            }
            val descriptor = gson.fromJson(plugin.describe(), PluginDescriptor::class.java) ?: return
            val connection = RemotePluginConnection(plugin, gson)
            removeRegistrations()
            for (serviceDescriptor in descriptor.services.orEmpty()) {
                val service = RemoteStadiusService.create(serviceDescriptor, connection) ?: continue
                // Both the service and its deep link provider claim the id;
                // skip the service if either is taken (e.g. "youtube").
                var registration: Registration? = null
                try {
                    registration = context.registerService(service)
                    val provider = context.registerServiceProvider(RemoteServiceProvider(service.id, service.name))
                    synchronized(registrations) { registrations += listOf(registration, provider) }
                } catch (e: IllegalStateException) {
                    registration?.remove()
                    Log.w(TAG, "Skipping service ${service.id} of plugin $id: its id is taken", e)
                }
            }
            for (featureDescriptor in descriptor.features.orEmpty()) {
                val registration = context.registerFeature(RemoteFeature(featureDescriptor))
                synchronized(registrations) { registrations += registration }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Couldn't connect to plugin $id", e)
        }
    }

    private fun removeRegistrations() {
        val toRemove = synchronized(registrations) {
            registrations.reversed().also { registrations.clear() }
        }
        toRemove.forEach { it.remove() }
    }

    override fun onDeactivate() {
        scope.coroutineContext.cancelChildren()
        connection?.let { appContext.unbindService(it) }
        connection = null
        removeRegistrations()
    }
}

/** Wraps one of a remote plugin's [PluginFeatureDescriptor]s as a host [Feature]. */
private class RemoteFeature(descriptor: PluginFeatureDescriptor) : Feature {
    override val id: String = descriptor.id
    override val name: String = descriptor.name
    override val navEntries: List<NavEntry> = mapNavEntries(descriptor.navEntries)
}

private fun mapNavEntries(entries: List<PluginNavEntry>?): List<NavEntry> =
    entries.orEmpty().map { NavEntry(it.label, it.uri, mapNavEntries(it.children)) }
