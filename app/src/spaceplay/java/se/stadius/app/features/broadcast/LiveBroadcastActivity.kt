package se.stadius.app.features.broadcast

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import se.stadius.app.R
import se.stadius.app.features.broadcast.LiveBroadcastService.Phase

/**
 * The camera of a live episode: the preview from [LiveBroadcastService] and the
 * controls to go live, pause and resume, and end. Leaving the screen (home, back or
 * ✕) keeps a broadcast that's on going in the service; its notification brings the
 * screen back. Closing it before going live leaves the episode ready for later.
 *
 * The orientation is locked to the one the screen opened in, so the picture keeps
 * its shape for the whole broadcast (portrait 720×1280, landscape 1280×720).
 */
class LiveBroadcastActivity : ComponentActivity() {
    private val surfaceCallback = object : SurfaceHolder.Callback {
        override fun surfaceCreated(holder: SurfaceHolder) {}
        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            preview?.let { LiveBroadcastService.instance?.attachPreview(it) }
        }
        override fun surfaceDestroyed(holder: SurfaceHolder) {
            LiveBroadcastService.instance?.detachPreview()
        }
    }
    private var preview: SurfaceView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val episodeId = intent.getStringExtra(LiveBroadcastService.EXTRA_EPISODE_ID)
            ?: LiveBroadcastService.state.value?.episodeId
        if (episodeId == null) {
            finish()
            return
        }
        val title = intent.getStringExtra(LiveBroadcastService.EXTRA_TITLE)
            ?: LiveBroadcastService.state.value?.title.orEmpty()
        val running = LiveBroadcastService.state.value?.takeIf { it.episodeId == episodeId }
        val portrait = running?.portrait ?: (resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE)
        requestedOrientation = if (portrait) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.BLACK

        if (running == null) {
            LiveBroadcastService.prepare(
                this, episodeId, title,
                intent.getStringExtra(LiveBroadcastService.EXTRA_STREAM_URL), portrait
            )
        }

        setContent {
            val state by LiveBroadcastService.state.collectAsState()
            BroadcastScreen(
                state = state?.takeIf { it.episodeId == episodeId },
                title = title,
                preview = {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            SurfaceView(context).also {
                                preview = it
                                it.holder.addCallback(surfaceCallback)
                            }
                        }
                    )
                },
                onGoLive = { LiveBroadcastService.goLive(this) },
                onPause = { LiveBroadcastService.pause(this) },
                onEnd = { LiveBroadcastService.end(this) },
                onSwitchCamera = { LiveBroadcastService.instance?.switchCamera() },
                onToggleMute = { LiveBroadcastService.instance?.toggleMute() },
                onClose = { close() },
            )
        }
    }

    override fun onStart() {
        super.onStart()
        // The service may have come up after the surface did.
        preview?.takeIf { it.holder.surface.isValid }?.let { LiveBroadcastService.instance?.attachPreview(it) }
    }

    @Deprecated("Back closes like ✕", ReplaceWith("close()"))
    override fun onBackPressed() {
        close()
    }

    /** Leaves the screen; a broadcast that hasn't started is let go, one that's on keeps going. */
    private fun close() {
        when (LiveBroadcastService.state.value?.phase) {
            Phase.LIVE, Phase.PAUSED, Phase.CONNECTING, Phase.ENDING -> {}
            Phase.ENDED -> LiveBroadcastService.clearEnded()
            else -> LiveBroadcastService.discard(this)
        }
        finish()
    }

    override fun onDestroy() {
        preview?.holder?.removeCallback(surfaceCallback)
        preview = null
        super.onDestroy()
    }

    companion object {
        fun intent(context: Context, episodeId: String, title: String, streamUrl: String?): Intent =
            Intent(context, LiveBroadcastActivity::class.java)
                .putExtra(LiveBroadcastService.EXTRA_EPISODE_ID, episodeId)
                .putExtra(LiveBroadcastService.EXTRA_TITLE, title)
                .putExtra(LiveBroadcastService.EXTRA_STREAM_URL, streamUrl)
    }
}

private val LiveRed = Color(0xFFE5262E)

@Composable
private fun BroadcastScreen(
    state: LiveBroadcastService.State?,
    title: String,
    preview: @Composable () -> Unit,
    onGoLive: () -> Unit,
    onPause: () -> Unit,
    onEnd: () -> Unit,
    onSwitchCamera: () -> Unit,
    onToggleMute: () -> Unit,
    onClose: () -> Unit,
) {
    var confirmEnd by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state?.liveSince) {
        while (state?.liveSince != null) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val phase = state?.phase

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (phase != Phase.ENDED) preview()

        // Top: close, status chip with running time and viewers, title.
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose, modifier = Modifier.size(40.dp).background(Color(0x66000000), CircleShape)) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close), tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                StatusChip(state, now)
                state?.viewersNow?.takeIf { phase == Phase.LIVE }?.let { viewers ->
                    Spacer(Modifier.width(8.dp))
                    Chip(pluralStringResource(R.plurals.livestream_viewers, viewers.toInt(), viewers.toInt()), Color(0x66000000))
                }
            }
            Spacer(Modifier.size(8.dp))
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 2)
            state?.message?.let {
                Spacer(Modifier.size(4.dp))
                Text(text = it, color = Color.White, fontSize = 14.sp, maxLines = 3)
            }
        }

        // Bottom: camera, mute and the broadcast's own buttons.
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (phase == Phase.ENDED) {
                Text(stringResource(R.string.livestream_ended), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(Modifier.size(16.dp))
                Button(onClick = onClose) { Text(stringResource(R.string.close)) }
                return@Column
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onSwitchCamera, enabled = state != null) {
                    Text(stringResource(R.string.livestream_switch_camera), color = Color.White)
                }
                OutlinedButton(onClick = onToggleMute, enabled = state != null) {
                    Text(
                        stringResource(if (state?.muted == true) R.string.livestream_unmute else R.string.livestream_mute),
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.size(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                when (phase) {
                    null, Phase.PREVIEW -> BigButton(stringResource(R.string.livestream_go_live), LiveRed, enabled = state != null, onClick = onGoLive)
                    Phase.CONNECTING -> {
                        BigButton(stringResource(R.string.livestream_pause), Color(0xFF3A3A40), onClick = onPause)
                        BigButton(stringResource(R.string.livestream_end), LiveRed, onClick = { confirmEnd = true })
                    }
                    Phase.LIVE -> {
                        BigButton(stringResource(R.string.livestream_pause), Color(0xFF3A3A40), onClick = onPause)
                        BigButton(stringResource(R.string.livestream_end), LiveRed, onClick = { confirmEnd = true })
                    }
                    Phase.PAUSED, Phase.FAILED -> {
                        BigButton(
                            stringResource(if (state.liveSince == null) R.string.livestream_go_live else R.string.livestream_resume),
                            LiveRed, onClick = onGoLive
                        )
                        if (state.liveSince != null) {
                            BigButton(stringResource(R.string.livestream_end), Color(0xFF3A3A40), onClick = { confirmEnd = true })
                        }
                    }
                    Phase.ENDING -> BigButton(stringResource(R.string.livestream_ending), Color(0xFF3A3A40), enabled = false, onClick = {})
                    Phase.ENDED -> {}
                }
            }
        }
    }

    if (confirmEnd) {
        AlertDialog(
            onDismissRequest = { confirmEnd = false },
            title = { Text(stringResource(R.string.livestream_end_title)) },
            text = { Text(stringResource(R.string.livestream_end_text)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmEnd = false
                    onEnd()
                }) { Text(stringResource(R.string.livestream_end)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmEnd = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

@Composable
private fun StatusChip(state: LiveBroadcastService.State?, now: Long) {
    val since = state?.liveSince
    val elapsed = if (since != null) formatElapsed((now - since) / 1000) else null
    when (state?.phase) {
        Phase.LIVE -> Chip(listOfNotNull(stringResource(R.string.livestream_live_badge), elapsed).joinToString(" · "), LiveRed)
        Phase.PAUSED -> Chip(listOfNotNull(stringResource(R.string.livestream_paused), elapsed).joinToString(" · "), Color(0xCC3A3A40))
        Phase.CONNECTING -> Chip(stringResource(R.string.livestream_connecting), Color(0xCC3A3A40))
        Phase.FAILED -> Chip(stringResource(R.string.livestream_failed), Color(0xCC3A3A40))
        Phase.ENDING -> Chip(stringResource(R.string.livestream_ending), Color(0xCC3A3A40))
        Phase.ENDED -> Chip(stringResource(R.string.livestream_ended), Color(0xCC3A3A40))
        else -> Chip(stringResource(R.string.livestream_ready), Color(0xCC3A3A40))
    }
}

@Composable
private fun Chip(text: String, background: Color) {
    Text(
        text = text,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = Modifier.background(background, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun BigButton(label: String, color: Color, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        modifier = Modifier.padding(4.dp)
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
    }
}

private fun formatElapsed(seconds: Long): String {
    val s = seconds.coerceAtLeast(0)
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
}
