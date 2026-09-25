package se.stadius.app.plugin

/**
 * A feature domain a [Plugin] activates - the Stadius equivalent of
 * Bungalow's Concept. Where a [Feature] is just a bundle of nav entries, a
 * Concept has its own activation/teardown and can register anything a
 * top-level plugin can (services, deep link providers, features, even other
 * concepts) through the same [PluginContext] it's activated with, so its
 * contributions are recorded and undone together with the rest of the
 * plugin's - undoing a Concept's own registration also calls its
 * [onDeactivate] and removes everything it contributed, in reverse.
 *
 * A plugin that wants "one Concept per feature domain, contributing
 * everything" (library, search, playlists...) registers each with
 * [PluginContext.registerConcept] instead of contributing everything
 * directly in [Plugin.onActivate].
 */
interface Concept {
    /** Stable id, unique among one plugin's concepts. */
    val id: String

    val name: String

    /** Contribute here, through [context] only - the same surface [Plugin.onActivate] gets. */
    fun onActivate(context: PluginContext)

    /** Release resources acquired in [onActivate]. Contributions are removed by the PluginManager. */
    fun onDeactivate() {}
}
