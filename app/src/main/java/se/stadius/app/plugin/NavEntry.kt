package se.stadius.app.plugin

/**
 * A named link to somewhere in the app: a spacify: deep link (see
 * se.stadius.app.deeplink), a service's own content, or a plain URL that
 * StadiusURINavigator.navigateStadiusUri knows how to open.
 *
 * The host equivalent of Bungalow's SidebarNode, minus the tree owned by
 * the window: Stadius has no open sidebar, so entries surface as a flat
 * "Quick links" list in Settings instead (see [NavRegistry]). [children]
 * is kept for parity with Bungalow's tree shape and future use; nothing
 * renders it yet.
 */
data class NavEntry(
    val label: String,
    val uri: String,
    val children: List<NavEntry> = emptyList()
)

/**
 * A simple bundle of [NavEntry] links a plugin or [Concept] contributes -
 * the Stadius equivalent of Bungalow's Feature ("a few screens + nav",
 * minus the screens: an installed plugin can't contribute Compose UI, see
 * the Plugins section of the README). Use a Feature when a domain has
 * nothing to activate or tear down beyond its entries; use a [Concept] when
 * it also needs its own services or teardown logic.
 */
interface Feature {
    /** Stable id, unique among one plugin's features. */
    val id: String

    val name: String

    val navEntries: List<NavEntry> get() = emptyList()
}

/**
 * Every [Feature] currently registered by an active plugin or [Concept].
 * Settings' Quick Links section reads this to build a flat, tappable list;
 * [se.stadius.app.plugin.PluginManager.changes] fires whenever it changes.
 */
object NavRegistry {
    private val features = java.util.concurrent.CopyOnWriteArrayList<Feature>()

    /** Every registered feature, in registration order. */
    val all: List<Feature> get() = features.toList()

    internal fun register(feature: Feature) {
        features.add(feature)
    }

    internal fun unregister(feature: Feature) {
        features.remove(feature)
    }
}
