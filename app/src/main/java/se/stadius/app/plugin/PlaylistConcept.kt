package se.stadius.app.plugin

import se.stadius.app.service.local.LocalPlaylistStadiusService

/**
 * Named playlists: on-device storage for [se.stadius.app.service.PlaylistStadiusService],
 * registered as its own Concept - rather than folded into [LibraryConcept] -
 * so a playlist-capable service isn't required to also be a full library,
 * and vice versa (see the class doc on
 * [se.stadius.app.service.PlaylistStadiusService]). A remote or
 * music-specific plugin can likewise register its own
 * `PlaylistStadiusService`, storing rows that point at whatever content
 * references it understands (`musik:` URIs, `spacify:` deep links, plain
 * `http(s)` links - see [se.stadius.app.service.PlaylistEntryResolver]) and
 * still drive the same [se.stadius.app.features.playlist.PlaylistScreen] /
 * [se.stadius.app.features.add_to_playlist.AddToPlaylistScreen] /
 * [se.stadius.app.features.create_playlist.CreatePlaylistScreen] views,
 * unchanged, through [se.stadius.app.service.StadiusServices.playlist].
 */
class PlaylistConcept : Concept {
    override val id = "playlists"
    override val name = "Playlists"

    override fun onActivate(context: PluginContext) {
        context.registerService(LocalPlaylistStadiusService(context.context))
        context.registerFeature(PlaylistFeature)
    }
}

/** Surfaces the playlists already listed on the Library screen as a Quick Link. */
private object PlaylistFeature : Feature {
    override val id = "playlists"
    override val name = "Playlists"
    override val navEntries = listOf(NavEntry("Your playlists", "stadius:library"))
}
