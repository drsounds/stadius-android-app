package se.stadius.app.plugin

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import se.stadius.app.deeplink.ServiceProvider
import se.stadius.app.deeplink.ServiceProviders
import se.stadius.app.plugin.remote.RemotePlugins
import se.stadius.app.service.StadiusService
import se.stadius.app.service.StadiusServices

/**
 * Discovers, activates and deactivates [Plugin]s.
 *
 * Plugins come from two places, built-ins first: [BuiltinPlugins], and apps
 * installed on the device that declare a Stadius plugin service (see
 * RemotePlugins). Each enabled plugin is activated with a recording
 * [PluginContext]; deactivating it replays the recorded registrations in
 * reverse, removing every service, deep link provider, [Concept] and
 * [Feature] it added.
 *
 * Built-in plugins are enabled until the user disables them. Installed ones
 * run third-party code, so they stay disabled until the user enables them
 * in Settings. The choice is saved per plugin.
 */
object PluginManager {
    private const val TAG = "PluginManager"
    private const val PREFS_NAME = "stadius_plugins"

    private var appContext: Context? = null
    private val plugins = LinkedHashMap<String, Plugin>()
    private val active = HashMap<String, Recorder>()

    private val _changes = MutableStateFlow(0)

    /** Changes whenever plugins or their contributions change, e.g. to refresh Settings. */
    val changes: StateFlow<Int> = _changes

    private fun notifyChanged() = _changes.update { it + 1 }

    /** Discovers and activates the enabled plugins, once. Safe to call repeatedly. */
    @Synchronized
    fun start(context: Context) {
        if (appContext != null) return
        val app = context.applicationContext
        appContext = app
        for (plugin in BuiltinPlugins.create() + RemotePlugins.discover(app)) {
            plugins[plugin.id] = plugin
        }
        for (plugin in plugins.values) {
            if (isEnabled(app, plugin)) activate(app, plugin)
        }
        notifyChanged()
    }

    /**
     * Picks up plugin apps installed or removed since [start]: activates new
     * ones the user has enabled and removes the ones that are gone.
     */
    @Synchronized
    fun refresh(context: Context) {
        start(context)
        val app = context.applicationContext
        val installed = RemotePlugins.discover(app).associateBy { it.id }
        var changed = false
        for (plugin in plugins.values.filter { it.source == PluginSource.INSTALLED && it.id !in installed }) {
            deactivate(plugin)
            plugins.remove(plugin.id)
            changed = true
        }
        for (plugin in installed.values.filter { it.id !in plugins }) {
            plugins[plugin.id] = plugin
            if (isEnabled(app, plugin)) activate(app, plugin)
            changed = true
        }
        if (changed) notifyChanged()
    }

    /** Every known plugin, enabled or not, built-ins first. */
    @Synchronized
    fun all(context: Context): List<Plugin> {
        start(context)
        return plugins.values.toList()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isEnabled(context: Context, plugin: Plugin): Boolean =
        prefs(context).getBoolean("enabled:${plugin.id}", plugin.source == PluginSource.BUILTIN)

    @Synchronized
    fun setEnabled(context: Context, id: String, enabled: Boolean) {
        start(context)
        val plugin = plugins[id] ?: return
        prefs(context).edit().putBoolean("enabled:$id", enabled).apply()
        if (enabled) activate(context.applicationContext, plugin) else deactivate(plugin)
        notifyChanged()
    }

    /** The plugin that registered the service [serviceId], if it's active. */
    @Synchronized
    fun pluginOf(serviceId: String): Plugin? =
        active.values.firstOrNull { it.hasService(serviceId) }?.plugin

    private fun activate(context: Context, plugin: Plugin) {
        if (plugin.id in active) return
        val recorder = Recorder(plugin, context)
        active[plugin.id] = recorder
        try {
            plugin.onActivate(recorder)
        } catch (e: Exception) {
            Log.e(TAG, "Couldn't activate plugin ${plugin.id}", e)
            active.remove(plugin.id)
            recorder.undo()
        }
    }

    private fun deactivate(plugin: Plugin) {
        val recorder = active.remove(plugin.id) ?: return
        try {
            plugin.onDeactivate()
        } catch (e: Exception) {
            Log.e(TAG, "Plugin ${plugin.id} failed to deactivate cleanly", e)
        }
        recorder.undo()
    }

    /**
     * The [PluginContext] a plugin is activated with: performs each
     * registration and remembers how to undo it. Remote plugins register
     * from a background thread, possibly after being deactivated; a closed
     * recorder ignores those.
     */
    private class Recorder(val plugin: Plugin, override val context: Context) : PluginContext {
        private val undoers = mutableListOf<Undoer>()
        private var closed = false

        private inner class Undoer(val serviceId: String?, private val undo: () -> Unit) : Registration {
            override fun remove() {
                val removed = synchronized(this@Recorder) { undoers.remove(this) }
                if (removed) {
                    undo()
                    notifyChanged()
                }
            }

            fun run() = undo()
        }

        private fun record(serviceId: String?, register: () -> Unit, undo: () -> Unit): Registration {
            synchronized(this) {
                if (closed) return Registration {}
                register()
                val undoer = Undoer(serviceId, undo)
                undoers.add(undoer)
                notifyChanged()
                return undoer
            }
        }

        override fun registerService(service: StadiusService): Registration = record(
            service.id,
            register = { StadiusServices.register(service) },
            undo = { StadiusServices.unregister(service) }
        )

        override fun registerServiceProvider(provider: ServiceProvider): Registration = record(
            null,
            register = { ServiceProviders.register(provider) },
            undo = { ServiceProviders.unregister(provider) }
        )

        override fun registerFeature(feature: Feature): Registration = record(
            null,
            register = { NavRegistry.register(feature) },
            undo = { NavRegistry.unregister(feature) }
        )

        override fun registerConcept(concept: Concept): Registration = record(
            null,
            // register() runs before this call's own Undoer is appended, so
            // undo() (which unwinds newest-first) calls onDeactivate before
            // tearing down whatever the concept itself registered here -
            // the same order a top-level plugin's onDeactivate runs in.
            register = { concept.onActivate(this) },
            undo = { concept.onDeactivate() }
        )

        @Synchronized
        fun hasService(serviceId: String): Boolean =
            undoers.any { it.serviceId.equals(serviceId, ignoreCase = true) }

        /** Removes every contribution, newest first, and ignores any later ones. */
        fun undo() {
            val toUndo = synchronized(this) {
                closed = true
                undoers.reversed().also { undoers.clear() }
            }
            for (undoer in toUndo) {
                try {
                    undoer.run()
                } catch (e: Exception) {
                    Log.e(TAG, "Couldn't remove a contribution of plugin ${plugin.id}", e)
                }
            }
            notifyChanged()
        }
    }
}
