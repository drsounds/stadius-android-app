package se.stadius.app.cast

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.mediarouter.app.MediaRouteButton
import androidx.mediarouter.app.MediaRouteChooserDialog
import androidx.mediarouter.app.MediaRouteControllerDialog
import coil.compose.rememberImagePainter
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.MediaQueueData
import com.google.android.gms.cast.MediaQueueItem
import com.google.android.gms.cast.MediaSeekOptions
import com.google.android.gms.cast.MediaStatus
import com.google.android.gms.cast.framework.CastButtonFactory
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.CastState
import com.google.android.gms.cast.framework.CastStateListener
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import com.google.android.gms.common.images.WebImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import se.stadius.app.R
import se.stadius.app.features.live.LiveChannel
import se.stadius.app.features.live.VirtualSchedule
import se.stadius.app.service.spacify.SpacifyApi
import java.util.Date

/**
 * Space Play's Google Cast support ([CastController]), on the Cast Application Framework with the
 * Default Media Receiver (see [CastOptionsProvider]).
 *
 * - Episodes and videos: VideoPlayerActivity binds its HLS player ([bindPlayer]). When a session
 *   starts (or is already on when the player opens) the item is loaded on the TV from where the
 *   phone was, with its title, show, description and cover; the phone's player is released and its
 *   controls drive the TV. When the session ends the phone plays on from where the TV was. Upcoming
 *   and expired items are never cast, and an item whose publish window closes while it's on the TV
 *   is stopped there.
 * - Live channels: VirtualLiveActivity binds its channel ([bindChannel]). The channel's web player
 *   can't be cast as it is, so the TV gets the channel's schedule instead: from what's on now, at
 *   the live offset, the airings of the next hours as a queue, each cut to its slot.
 */
internal class SpacePlayCast private constructor(private val app: Context) : CastController {
    companion object {
        private const val TAG = "SpacePlayCast"
        private const val PROGRESS_INTERVAL_MS = 1000L
        /** How far ahead a channel's schedule is queued on the TV. */
        private const val CHANNEL_QUEUE_HOURS = 6
        private const val CHANNEL_QUEUE_MAX = 50
        private const val CUSTOM_CONTENT_ID = "spaceplayContentId"
        private const val CUSTOM_CHANNEL = "spaceplayChannel"
        private const val CUSTOM_UNPUBLISHED_AT = "unpublishedAt"
        private const val META_DESCRIPTION = "description"

        @Volatile
        private var instance: SpacePlayCast? = null

        fun get(context: Context): SpacePlayCast =
            instance ?: synchronized(this) {
                instance ?: SpacePlayCast(context.applicationContext).also { instance = it }
            }
    }

    /** Null until the Cast framework is up, and for good without Google Play services. */
    private val castContext = MutableStateFlow<CastContext?>(null)

    /** What the TV plays, for the mini controller; null while not casting. */
    private val nowCasting = MutableStateFlow<NowCasting?>(null)

    /** Run once the Cast framework is up (never without Google Play services). */
    private val pending = mutableListOf<(CastContext) -> Unit>()

    init {
        try {
            CastContext.getSharedInstance(app, ContextCompat.getMainExecutor(app))
                .addOnSuccessListener { context ->
                    castContext.value = context
                    watchSessions(context)
                    pending.toList().forEach { it(context) }
                    pending.clear()
                }
                .addOnFailureListener { Log.w(TAG, "Cast isn't available", it) }
        } catch (e: Exception) {
            // No (or too old) Google Play services: the app works on without casting.
            Log.w(TAG, "Cast isn't available", e)
        }
    }

    private fun whenReady(block: (CastContext) -> Unit) {
        val context = castContext.value
        if (context != null) block(context) else pending.add(block)
    }

    private fun deviceName(session: CastSession?): String =
        session?.castDevice?.friendlyName?.takeIf { it.isNotBlank() } ?: app.getString(R.string.cast_device_fallback)

    private fun castingStatus(session: CastSession?): String =
        app.getString(R.string.cast_casting_to, deviceName(session))

    // ---- Buttons ------------------------------------------------------------------------------

    override fun addCastButton(container: ViewGroup) {
        val button = MediaRouteButton(container.context)
        button.contentDescription = container.context.getString(R.string.cast_button)
        whenReady { CastButtonFactory.setUpMediaRouteButton(app, button) }
        container.removeAllViews()
        container.addView(button)
        container.visibility = View.VISIBLE
    }

    @Composable
    override fun CastButton(tint: Color) {
        val context = castContext.collectAsState().value ?: return
        var state by remember(context) { mutableIntStateOf(context.castState) }
        DisposableEffect(context) {
            val listener = CastStateListener { state = it }
            context.addCastStateListener(listener)
            onDispose { context.removeCastStateListener(listener) }
        }
        if (state == CastState.NO_DEVICES_AVAILABLE) return
        val activity = LocalContext.current
        val connected = state == CastState.CONNECTED || state == CastState.CONNECTING
        IconButton(onClick = { showRouteDialog(activity, context) }) {
            Icon(
                painter = painterResource(if (connected) R.drawable.ic_cast_connected else R.drawable.outline_cast_24),
                contentDescription = stringResource(R.string.cast_button),
                tint = tint,
            )
        }
    }

    /**
     * What the Cast SDK's MediaRouteButton does on a tap. It can't be used in Compose here:
     * MainActivity is a ComponentActivity, and the button shows its dialogs as fragments.
     */
    private fun showRouteDialog(activity: Context, context: CastContext) {
        try {
            if (context.castState == CastState.CONNECTED) {
                MediaRouteControllerDialog(activity).show()
            } else {
                val selector = context.mergedSelector ?: return
                MediaRouteChooserDialog(activity).apply { routeSelector = selector }.show()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't show the Cast dialog", e)
        }
    }

    // ---- Mini controller ----------------------------------------------------------------------

    data class NowCasting(
        val device: String,
        val title: String,
        val subtitle: String?,
        val imageUrl: String?,
        val playing: Boolean,
        val positionMs: Long,
        val durationMs: Long,
    )

    /** Keeps [nowCasting] up to date for whichever session is on, whatever started it. */
    private fun watchSessions(context: CastContext) {
        val callback = object : RemoteMediaClient.Callback() {
            override fun onStatusUpdated() = refreshNowCasting(context)
            override fun onMetadataUpdated() = refreshNowCasting(context)
            override fun onQueueStatusUpdated() = refreshNowCasting(context)
        }
        val progress = RemoteMediaClient.ProgressListener { _, _ -> refreshNowCasting(context) }
        fun watch(session: CastSession) {
            session.remoteMediaClient?.let {
                it.unregisterCallback(callback)
                it.removeProgressListener(progress)
                it.registerCallback(callback)
                it.addProgressListener(progress, PROGRESS_INTERVAL_MS)
            }
            refreshNowCasting(context)
        }
        context.sessionManager.addSessionManagerListener(object : SessionListener() {
            override fun onSessionStarted(session: CastSession, sessionId: String) = watch(session)
            override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) = watch(session)
            override fun onSessionEnded(session: CastSession, error: Int) {
                nowCasting.value = null
            }
            override fun onSessionSuspended(session: CastSession, reason: Int) {
                nowCasting.value = null
            }
        }, CastSession::class.java)
        context.sessionManager.currentCastSession?.let { watch(it) }
    }

    private fun refreshNowCasting(context: CastContext) {
        val session = context.sessionManager.currentCastSession
        val client = session?.remoteMediaClient
        val info = client?.mediaInfo
        val state = client?.playerState ?: MediaStatus.PLAYER_STATE_UNKNOWN
        if (session == null || !session.isConnected || info == null ||
            state == MediaStatus.PLAYER_STATE_IDLE || state == MediaStatus.PLAYER_STATE_UNKNOWN
        ) {
            nowCasting.value = null
            return
        }
        val metadata = info.metadata
        nowCasting.value = NowCasting(
            device = deviceName(session),
            title = metadata?.getString(MediaMetadata.KEY_TITLE) ?: "",
            subtitle = metadata?.getString(MediaMetadata.KEY_SUBTITLE),
            imageUrl = metadata?.images?.firstOrNull()?.url?.toString(),
            playing = client.isPlaying || client.isBuffering,
            positionMs = client.approximateStreamPosition,
            durationMs = client.streamDuration.takeIf { it > 0 } ?: info.streamDuration,
        )
    }

    @Composable
    override fun MiniController() {
        val casting = nowCasting.collectAsState().value ?: return
        val context = castContext.collectAsState().value ?: return
        val activity = LocalContext.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable {
                    activity.startActivity(Intent(activity, ExpandedControlsActivity::class.java))
                }
        ) {
            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (casting.imageUrl != null) {
                    Image(
                        painter = rememberImagePainter(casting.imageUrl),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(width = 64.dp, height = 36.dp).clip(RoundedCornerShape(4.dp)),
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = casting.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.cast_casting_to, casting.device),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }
                IconButton(onClick = {
                    val client = context.sessionManager.currentCastSession?.remoteMediaClient
                    if (casting.playing) client?.pause() else client?.play()
                }) {
                    Icon(
                        painter = painterResource(if (casting.playing) R.drawable.ic_cast_pause else R.drawable.ic_cast_play),
                        contentDescription = stringResource(if (casting.playing) R.string.cast_pause else R.string.cast_play),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (casting.durationMs > 0) {
                LinearProgressIndicator(
                    progress = { (casting.positionMs.toFloat() / casting.durationMs).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.Transparent,
                )
            } else {
                Box(Modifier.height(2.dp))
            }
        }
    }

    // ---- Episodes and videos ------------------------------------------------------------------

    override fun bindPlayer(activity: AppCompatActivity, host: CastPlayerHost): CastPlayerBinding =
        PlayerBinding(host).also { binding -> whenReady { binding.start(it) } }

    private inner class PlayerBinding(private val host: CastPlayerHost) :
        CastPlayerBinding, SessionListener(), RemoteMediaClient.ProgressListener {
        private var context: CastContext? = null
        private var session: CastSession? = null
        private var media: CastMedia? = null
        private var released = false
        private val callback = object : RemoteMediaClient.Callback() {
            override fun onStatusUpdated() = reportState()
        }

        override val isCasting: Boolean get() = session != null

        fun start(context: CastContext) {
            if (released) return
            this.context = context
            context.sessionManager.addSessionManagerListener(this, CastSession::class.java)
            context.sessionManager.currentCastSession?.takeIf { it.isConnected }?.let { attach(it) }
        }

        private fun attach(session: CastSession) {
            val client = session.remoteMediaClient ?: return
            val media = host.castMedia() ?: return
            if (!media.isAvailable || media.availableUntil?.let { !it.after(Date()) } == true) {
                host.onCastRefused(app.getString(R.string.cast_not_available))
                return
            }
            this.session = session
            this.media = media
            client.registerCallback(callback)
            client.addProgressListener(this, PROGRESS_INTERVAL_MS)
            val onTv = client.mediaInfo?.customData?.optString(CUSTOM_CONTENT_ID)
            val idle = client.playerState == MediaStatus.PLAYER_STATE_IDLE ||
                client.playerState == MediaStatus.PLAYER_STATE_UNKNOWN
            if (onTv != media.contentId || idle) {
                // Hand over from the phone: the TV picks up where it was, playing or paused as it was.
                val request = MediaLoadRequestData.Builder()
                    .setMediaInfo(mediaInfo(media))
                    .setAutoplay(host.isLocalPlaying())
                    .setCurrentTime(host.localPositionMs())
                    .build()
                client.load(request)
            }
            host.onCastStarted(castingStatus(session))
        }

        private fun detach(): Pair<Long, Boolean>? {
            val session = session ?: return null
            val client = session.remoteMediaClient
            val position = client?.approximateStreamPosition ?: 0L
            val playing = client?.let { it.isPlaying || it.isBuffering } ?: false
            client?.unregisterCallback(callback)
            client?.removeProgressListener(this)
            this.session = null
            return position to playing
        }

        /** Whether the TV still plays this player's item (a mini controller elsewhere may have changed it). */
        private fun ownsRemote(client: RemoteMediaClient): Boolean =
            client.mediaInfo?.customData?.optString(CUSTOM_CONTENT_ID) == media?.contentId

        private fun reportState() {
            val client = session?.remoteMediaClient ?: return
            if (!ownsRemote(client)) return
            val ended = client.playerState == MediaStatus.PLAYER_STATE_IDLE &&
                client.idleReason == MediaStatus.IDLE_REASON_FINISHED
            host.onRemoteState(
                positionMs = if (ended) client.streamDuration else client.approximateStreamPosition,
                durationMs = client.streamDuration,
                playing = client.isPlaying || client.isBuffering,
                ended = ended,
            )
        }

        override fun onProgressUpdated(progressMs: Long, durationMs: Long) {
            val client = session?.remoteMediaClient ?: return
            if (!ownsRemote(client)) return
            // The publish window closed while it played: take it off the TV, as the server would.
            val until = media?.availableUntil
            if (until != null && !until.after(Date()) && client.playerState != MediaStatus.PLAYER_STATE_IDLE) {
                client.stop()
                host.onCastRefused(app.getString(R.string.cast_expired))
                return
            }
            reportState()
        }

        override fun onSessionStarted(session: CastSession, sessionId: String) = attach(session)
        override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) = attach(session)

        // Read where the TV was before the session's gone; the client can't be asked afterwards.
        private var lastRemote: Pair<Long, Boolean>? = null
        override fun onSessionEnding(session: CastSession) {
            lastRemote = detach()
        }

        // A suspended session (the connection dropped for a moment) usually resumes: the TV plays on.
        override fun onSessionEnded(session: CastSession, error: Int) = handBack()

        private fun handBack() {
            val (position, playing) = lastRemote ?: detach() ?: return
            lastRemote = null
            host.onCastEnded(position, playing)
        }

        override fun play() {
            session?.remoteMediaClient?.let {
                if (it.playerState == MediaStatus.PLAYER_STATE_IDLE) media?.let { m ->
                    it.load(MediaLoadRequestData.Builder().setMediaInfo(mediaInfo(m)).setAutoplay(true).build())
                } else it.play()
            }
        }

        override fun pause() {
            session?.remoteMediaClient?.pause()
        }

        override fun seekTo(positionMs: Long) {
            session?.remoteMediaClient?.seek(MediaSeekOptions.Builder().setPosition(positionMs).build())
        }

        override fun release() {
            released = true
            detach()
            context?.sessionManager?.removeSessionManagerListener(this, CastSession::class.java)
        }
    }

    private fun mediaInfo(media: CastMedia): MediaInfo {
        val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_GENERIC).apply {
            putString(MediaMetadata.KEY_TITLE, media.title)
            (media.subtitle ?: media.description)?.let { putString(MediaMetadata.KEY_SUBTITLE, it) }
            media.description?.let { putString(META_DESCRIPTION, it) }
            media.imageUrl?.let { addImage(WebImage(Uri.parse(it))) }
        }
        val custom = JSONObject().apply {
            put(CUSTOM_CONTENT_ID, media.contentId)
            media.availableUntil?.let { put(CUSTOM_UNPUBLISHED_AT, it.time) }
        }
        return MediaInfo.Builder(media.contentId)
            .setContentUrl(media.url)
            .setContentType(media.contentType)
            .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
            .setMetadata(metadata)
            .apply { media.durationMs?.takeIf { it > 0 }?.let { setStreamDuration(it) } }
            .setCustomData(custom)
            .build()
    }

    // ---- Live channels ------------------------------------------------------------------------

    override fun bindChannel(activity: AppCompatActivity, host: CastChannelHost): CastChannelBinding =
        ChannelBinding(activity, host).also { binding -> whenReady { binding.start(it) } }

    private inner class ChannelBinding(
        private val activity: AppCompatActivity,
        private val host: CastChannelHost,
    ) : CastChannelBinding, SessionListener() {
        private var context: CastContext? = null
        private var session: CastSession? = null
        private var released = false

        override val isCasting: Boolean get() = session != null

        fun start(context: CastContext) {
            if (released) return
            this.context = context
            context.sessionManager.addSessionManagerListener(this, CastSession::class.java)
            context.sessionManager.currentCastSession?.takeIf { it.isConnected }?.let { attach(it) }
        }

        private fun attach(session: CastSession) {
            val client = session.remoteMediaClient ?: return
            this.session = session
            host.onCastStarted(castingStatus(session))
            val onTv = client.mediaInfo?.customData?.optString(CUSTOM_CHANNEL)
            if (onTv == host.channelKey && client.playerState != MediaStatus.PLAYER_STATE_IDLE) return
            activity.lifecycleScope.launch {
                val channel = try {
                    withContext(Dispatchers.IO) { SpacifyApi(app).publicPlayChannel(host.channelKey) }
                        ?.let { VirtualSchedule.parseChannel(it) }
                } catch (e: Exception) {
                    Log.w(TAG, "Couldn't load the channel to cast", e)
                    null
                }
                if (released || this@ChannelBinding.session !== session) return@launch
                val queue = channel?.let { channelQueue(it) }
                if (queue == null) {
                    host.onCastRefused(app.getString(R.string.cast_channel_nothing))
                    return@launch
                }
                client.load(queue)
            }
        }

        override fun onSessionStarted(session: CastSession, sessionId: String) = attach(session)
        override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) = attach(session)
        override fun onSessionEnded(session: CastSession, error: Int) = end()

        private fun end() {
            if (session == null) return
            session = null
            if (!released) host.onCastEnded()
        }

        override fun release() {
            released = true
            session = null
            context?.sessionManager?.removeSessionManagerListener(this, CastSession::class.java)
        }
    }

    /**
     * The channel's coming hours as a queue for the TV, from what's on now at the live offset. Each
     * airing plays from where it starts in its file and for its slot only, so a programme a
     * broadcast cuts short stops when the broadcast begins, as on the channel's own player. Airings
     * without a stream (not public, not ready, outside their publish window) are left out. Null
     * when nothing castable is on.
     */
    private fun channelQueue(channel: LiveChannel): MediaLoadRequestData? {
        val now = System.currentTimeMillis().toDouble()
        val timeline = VirtualSchedule.timeline(channel, now, now + CHANNEL_QUEUE_HOURS * 3_600_000.0)
        val items = timeline
            .filter { it.endMs > now && it.item.streamUrl != null }
            .take(CHANNEL_QUEUE_MAX)
            .map { airing ->
                val from = maxOf(airing.startMs, now)
                val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_GENERIC).apply {
                    putString(MediaMetadata.KEY_TITLE, airing.title)
                    putString(MediaMetadata.KEY_SUBTITLE, airing.item.showTitle ?: channel.name)
                    (airing.item.imageUrl ?: channel.imageUrl)?.let { addImage(WebImage(Uri.parse(it))) }
                }
                val info = MediaInfo.Builder(airing.item.uri)
                    .setContentUrl(airing.item.streamUrl!!)
                    .setContentType(airing.item.streamContentType ?: "application/x-mpegURL")
                    .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
                    .setMetadata(metadata)
                    .setCustomData(JSONObject().put(CUSTOM_CHANNEL, channel.key).put("airing", airing.key))
                    .build()
                MediaQueueItem.Builder(info)
                    .setAutoplay(true)
                    .setStartTime(airing.item.fileStart + (from - airing.startMs) / 1000.0)
                    .setPlaybackDuration((airing.endMs - from) / 1000.0)
                    .build()
            }
        if (items.isEmpty()) return null
        val queue = MediaQueueData.Builder()
            .setName(channel.name)
            .setQueueType(MediaQueueData.MEDIA_QUEUE_TYPE_LIVE_TV)
            .setItems(items)
            .setStartIndex(0)
            .setRepeatMode(MediaStatus.REPEAT_MODE_REPEAT_OFF)
            .build()
        return MediaLoadRequestData.Builder()
            .setQueueData(queue)
            .setAutoplay(true)
            .setCustomData(JSONObject().put(CUSTOM_CHANNEL, channel.key))
            .build()
    }
}

/** A SessionManagerListener that ignores what it isn't told to handle. */
internal abstract class SessionListener : SessionManagerListener<CastSession> {
    override fun onSessionStarting(session: CastSession) {}
    override fun onSessionStarted(session: CastSession, sessionId: String) {}
    override fun onSessionStartFailed(session: CastSession, error: Int) {}
    override fun onSessionEnding(session: CastSession) {}
    override fun onSessionEnded(session: CastSession, error: Int) {}
    override fun onSessionResuming(session: CastSession, sessionId: String) {}
    override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {}
    override fun onSessionResumeFailed(session: CastSession, error: Int) {}
    override fun onSessionSuspended(session: CastSession, reason: Int) {}
}
