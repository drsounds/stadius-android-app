package se.stadius.app.service

import android.content.Context
import android.util.Log
import se.stadius.app.deeplink.DeepLink
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.models.Node
import se.stadius.app.music.MusikRef
import se.stadius.app.music.MusikUri
import se.stadius.app.service.web.WebSkyloftService

/**
 * Turns a [se.stadius.app.models.PlaylistEntry.uri] back into the [Node] it
 * names, by asking whichever registered service can load that kind of
 * reference - never a vendor-bound copy stored alongside it. This is what
 * lets a storage-only [PlaylistStadiusService] (see
 * [se.stadius.app.service.local.LocalPlaylistStadiusService]) keep only a
 * portable reference on disk: any client resolves the same reference on
 * whatever services it has installed.
 *
 * A row's [uri] is one of:
 *  - a `musik:` URI (RFC-0002) or legacy `spacify:` content ref - resolved
 *    by asking every [MusicStadiusService] to look the recording up, first
 *    by ISRC, then by name (see [MusikUri]);
 *  - a `spacify:` app deep link (see [DeepLinks]) - resolved through the
 *    matching capability of the service it names ([ShowStadiusService] for
 *    a show/season/episode);
 *  - a `stadius:<type>:<id>` reference - [se.stadius.app.models.Node.uri]'s
 *    own default (a node whose `uri` was never explicitly set falls back to
 *    exactly this), and what e.g. YouTubeStadiusService's show/season/
 *    episode mapping functions set explicitly. Unlike a `spacify:` deep
 *    link it names no provider, so it resolves through the *default* show
 *    service - resolved via [resolveStadiusUri];
 *  - a plain `http(s)` link that no [se.stadius.app.deeplink.ServiceProvider]
 *    claims - resolved through [WebSkyloftService], the default "WebService"
 *    fallback that reads the page's Open Graph tags and caches them.
 */
object PlaylistEntryResolver {
    private const val TAG = "PlaylistEntryResolver"
    private const val STADIUS_SCHEME = "stadius:"

    suspend fun resolve(context: Context, uri: String): Node? {
        if (uri.isBlank()) return null
        return try {
            MusikUri.parse(uri)?.let { return resolveMusik(context, it, uri) }
            DeepLinks.parse(uri)?.let { return resolveDeepLink(context, it) }
            if (uri.startsWith(STADIUS_SCHEME, ignoreCase = true)) {
                resolveStadiusUri(context, uri)
            } else if (uri.startsWith("http://", true) || uri.startsWith("https://", true)) {
                // The registered instance is preferred (it's what Settings'
                // toggle for it affects), but this is the fallback of last
                // resort for *any* http(s) link - if the lookup ever comes
                // back null (disabled, or some plugin-registry edge case),
                // fall back to a fresh instance rather than silently
                // resolving to nothing.
                val service = StadiusServices.resolve<WebSkyloftService>(context, WebSkyloftService.ID)
                    ?: WebSkyloftService(context)
                service.resolve(uri)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Couldn't resolve playlist entry $uri", e)
            null
        }
    }

    /** Resolves a `stadius:<type>:<id>` reference - see the class doc. */
    private suspend fun resolveStadiusUri(context: Context, uri: String): Node? {
        val segments = uri.substring(STADIUS_SCHEME.length).split(':')
        val type = segments.getOrNull(0) ?: return null
        val id = segments.getOrNull(1) ?: return null
        return when (type) {
            DeepLinks.TYPE_EPISODE -> StadiusServices.show(context).getEpisode(id, false)
            DeepLinks.TYPE_SHOW -> StadiusServices.show(context).getShow(id, false)
            DeepLinks.TYPE_SEASON -> StadiusServices.show(context).getSeasonById(id)
            else -> null
        }
    }

    private suspend fun resolveMusik(context: Context, ref: MusikRef, uri: String): Node {
        for (service in StadiusServices.all<MusicStadiusService>(context)) {
            val track = try {
                when (ref) {
                    is MusikRef.Isrc -> service.lookupByIsrc(ref.isrc)
                    is MusikRef.Name -> service.lookupByName(ref.artist, ref.release, ref.track, ref.name, ref.version)
                    // iswc/upc/isni/ipi/genre/mood name entities the library UI
                    // will grow pages/filters for later (musik-uri-scheme.md);
                    // not resolvable to a playable entry yet.
                    else -> null
                }
            } catch (e: Exception) {
                Log.e(TAG, "${service.id} failed to look up $uri", e)
                null
            }
            if (track != null) {
                track.uri = uri
                return track
            }
        }
        // No installed service can play it (yet): keep the row visible as an
        // unresolved reference instead of silently dropping it - see
        // RFC-0001 §7's "approximate" match guidance.
        return unresolvedNode(uri, ref.displayName)
    }

    private suspend fun resolveDeepLink(context: Context, link: DeepLink): Node? = when (link.type) {
        DeepLinks.TYPE_EPISODE -> StadiusServices.show(context, link.provider).getEpisode(link.id, false)
        DeepLinks.TYPE_SHOW -> StadiusServices.show(context, link.provider).getShow(link.id, false)
        DeepLinks.TYPE_SEASON -> StadiusServices.show(context, link.provider).getSeasonById(link.id)
        else -> null
    }

    private fun unresolvedNode(uri: String, label: String): Node = Node().apply {
        this.uri = uri
        type = "unresolved"
        name = label
    }
}
