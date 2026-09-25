package se.stadius.app.plugin

import android.content.Context
import se.stadius.app.deeplink.ServiceProvider
import se.stadius.app.service.StadiusService

enum class PluginSource {
    /** Compiled into the app (see [BuiltinPlugins]). Can be disabled, not removed. */
    BUILTIN,

    /** A separate Android app implementing the plugin SDK (see RemotePlugin). */
    INSTALLED
}

/**
 * A Stadius plugin ("app"): the unit that contributes services and anything
 * else pluggable to the app - directly, or grouped into one or more
 * [Concept]s. When enabled, the [PluginManager] activates it with a
 * [PluginContext] that records every contribution, so deactivating it
 * removes them all again and leaves no trace.
 *
 * Built-in plugins implement this directly; plugins shipped as separate
 * Android packages are wrapped in a RemotePlugin, which forwards to them
 * over Binder (see the plugin-sdk module).
 */
interface Plugin {
    /** Stable id, also the key its enabled state is saved under. */
    val id: String

    /** Human readable name, e.g. "YouTube". */
    val name: String

    val source: PluginSource

    /** Contribute here, through [context] only. */
    fun onActivate(context: PluginContext)

    /** Release resources. Contributions are removed by the PluginManager. */
    fun onDeactivate() {}
}

/**
 * What a [Plugin] contributes through. Every registration is recorded
 * against the plugin and undone when it's deactivated; a [Registration]
 * also lets the plugin remove one itself earlier, e.g. when a remote
 * plugin's process dies.
 */
interface PluginContext {
    /** The application context. */
    val context: Context

    /** Adds [service] to StadiusServices. Throws if its id is taken. */
    fun registerService(service: StadiusService): Registration

    /** Adds a deep link provider, so spacify:service:<id>:... links resolve. Throws if its id is taken. */
    fun registerServiceProvider(provider: ServiceProvider): Registration

    /** Adds [feature]'s nav entries to [NavRegistry] (Settings' Quick Links). */
    fun registerFeature(feature: Feature): Registration

    /**
     * Activates [concept] with this same context, so everything it
     * registers - services, features, even nested concepts - is recorded
     * and undone together with the rest of the plugin's contributions.
     */
    fun registerConcept(concept: Concept): Registration
}

/** A contribution a plugin made, which it can [remove] again. */
fun interface Registration {
    fun remove()
}
