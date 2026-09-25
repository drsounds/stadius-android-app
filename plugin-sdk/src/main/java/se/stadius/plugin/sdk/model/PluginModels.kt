package se.stadius.plugin.sdk.model

// The content a plugin hands to Stadius. These are deliberately small and
// independent of the app's own models, so plugins build against a stable API;
// the app maps them onto its models. Ids are the plugin's own and only need
// to be unique within one plugin service.

data class PluginUser(
    val id: String,
    val username: String,
    val imageUrl: String? = null
)

/** A show: a series of seasons, e.g. a podcast or a channel. */
data class PluginShow(
    val id: String,
    val name: String,
    val description: String = "",
    val imageUrl: String? = null,
    /** Link to the show on the plugin's own site, if any. */
    val url: String? = null,
    val isVideo: Boolean = false,
    val seasons: List<PluginSeason> = emptyList()
)

data class PluginSeason(
    val id: String,
    val name: String,
    val description: String = "",
    val number: Int = 0,
    val imageUrl: String? = null,
    val url: String? = null,
    /** The show it belongs to, without its seasons (to keep payloads small). */
    val show: PluginShow? = null,
    val episodes: List<PluginEpisode> = emptyList()
)

data class PluginEpisode(
    val id: String,
    val name: String,
    val description: String = "",
    val number: Int = 0,
    val imageUrl: String? = null,
    val url: String? = null,
    val durationSeconds: Long = 0,
    /** Publication time, in milliseconds since the epoch. */
    val publishedAt: Long? = null,
    val isVideo: Boolean = false,
    /** The media to play: a direct audio/video URL. */
    val mediaUrl: String? = null,
    /** MIME type of [mediaUrl], e.g. "audio/mpeg". */
    val mediaType: String? = null,
    /**
     * The show (with its seasons) and season it belongs to. Stadius shows
     * the show on the episode page, so getEpisode should fill these in.
     */
    val show: PluginShow? = null,
    val season: PluginSeason? = null
)

/** A browse page: a named collection of items. */
data class PluginHub(
    val id: String,
    val name: String,
    val description: String = "",
    val items: List<PluginHubItem> = emptyList()
)

data class PluginHubItem(
    /** "show", "season" or "episode". */
    val type: String,
    val id: String,
    val name: String,
    val description: String = "",
    val imageUrl: String? = null
)

data class PluginSearchResult(
    val shows: List<PluginShow> = emptyList(),
    val episodes: List<PluginEpisode> = emptyList()
)

/** A named link, see se.stadius.plugin.sdk.PluginFeature. */
data class PluginNavEntry(
    val label: String,
    val uri: String,
    val children: List<PluginNavEntry> = emptyList()
)

data class PluginFeatureDescriptor(
    val id: String,
    val name: String,
    val navEntries: List<PluginNavEntry> = emptyList()
)

// Protocol envelopes (see IStadiusPlugin).

data class PluginDescriptor(
    val id: String,
    val name: String,
    val apiVersion: Int,
    val services: List<PluginServiceDescriptor>,
    val features: List<PluginFeatureDescriptor> = emptyList()
)

data class PluginServiceDescriptor(
    val id: String,
    val name: String,
    /** StadiusPluginContract.CAPABILITY_* values. */
    val capabilities: List<String>,
    /** A PluginAuthMethod name. */
    val authMethod: String
)
