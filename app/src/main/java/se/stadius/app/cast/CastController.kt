package se.stadius.app.cast

import android.content.Context
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import java.util.Date

/**
 * Casting to a Chromecast or Google TV (Google Cast). Only Space Play casts: its implementation and
 * the Cast SDK live in the spaceplay flavor (src/spaceplay/java/se/stadius/app/cast), and the
 * stadius flavor's [CastFlavor] answers null, so everything here is a no-op there. Code in src/main
 * reaches it through [Cast.controller] and never touches the Cast SDK itself.
 */
object Cast {
    /** The app's cast support, or null where there is none (Stadius, or no Google Play services). */
    fun controller(context: Context): CastController? = CastFlavor.controller(context.applicationContext)
}

/** Something to cast: an episode or video's stream and what the TV shows about it. */
data class CastMedia(
    /** Identifies the item on the TV (its spacify: URI or its URL), so the app knows when it's already on. */
    val contentId: String,
    val url: String,
    /** E.g. application/x-mpegURL for Mux HLS. */
    val contentType: String,
    val title: String,
    /** The show it belongs to. */
    val subtitle: String?,
    val description: String?,
    val imageUrl: String?,
    val durationMs: Long?,
    /** When it stops being published (the receiver is stopped then). */
    val availableUntil: Date?,
    /** False for upcoming and expired items: those are never cast. */
    val isAvailable: Boolean,
)

/** The video player's side of casting (VideoPlayerActivity's HLS player). All calls come on the main thread. */
interface CastPlayerHost {
    /** What the player is playing, or null when it has nothing castable. */
    fun castMedia(): CastMedia?

    /** Where the local player is, so the TV picks up from there. */
    fun localPositionMs(): Long

    /** Whether the local player is meant to play, so the TV does the same. */
    fun isLocalPlaying(): Boolean

    /** The TV took over: release the local player. [status] is e.g. "Casting to Living room". */
    fun onCastStarted(status: String)

    /** What the TV is doing, about once a second while casting. */
    fun onRemoteState(positionMs: Long, durationMs: Long, playing: Boolean, ended: Boolean)

    /** Casting stopped: play on in the app from [positionMs]. */
    fun onCastEnded(positionMs: Long, playing: Boolean)

    /** Something can't be cast (e.g. it's no longer published); [message] is for a toast. */
    fun onCastRefused(message: String)
}

/** The player's controls while it casts. */
interface CastPlayerBinding {
    val isCasting: Boolean
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun release()
}

/** A live channel's side of casting (VirtualLiveActivity). */
interface CastChannelHost {
    /** The channel's key (its slug, identifier or uuid). */
    val channelKey: String

    /** The TV took over: stop the WebView's stream. */
    fun onCastStarted(status: String)

    /** Casting stopped: tune in again in the app. */
    fun onCastEnded()

    fun onCastRefused(message: String)
}

interface CastChannelBinding {
    val isCasting: Boolean
    fun release()
}

interface CastController {
    /** Puts the Cast button into [container] (in an AppCompat activity's view), shown while there are devices. */
    fun addCastButton(container: ViewGroup)

    /** The Cast button for Compose app bars; draws nothing while there's no device to cast to. */
    @Composable
    fun CastButton(tint: Color)

    /** The mini controller over the bottom bar while something plays on a TV; a tap opens the expanded controller. */
    @Composable
    fun MiniController()

    /** Casts [host]'s media whenever a Cast session is (or becomes) active, until [CastPlayerBinding.release]. */
    fun bindPlayer(activity: AppCompatActivity, host: CastPlayerHost): CastPlayerBinding

    /** Casts [host]'s channel whenever a Cast session is (or becomes) active, until [CastChannelBinding.release]. */
    fun bindChannel(activity: AppCompatActivity, host: CastChannelHost): CastChannelBinding
}
