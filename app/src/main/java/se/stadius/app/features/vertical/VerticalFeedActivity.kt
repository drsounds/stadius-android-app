package se.stadius.app.features.vertical

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import coil.compose.rememberImagePainter
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.util.MimeTypes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import se.stadius.app.R
import se.stadius.app.deeplink.SpacifyServiceProvider
import se.stadius.app.features.player.FastStart
import se.stadius.app.models.Vertical
import se.stadius.app.models.VerticalFeed
import se.stadius.app.service.StadiusServices

/**
 * Verticals as a TikTok-style feed: one vertical a screen, swiped up and down. The vertical in view
 * plays (and loops) - a video in one shared ExoPlayer, an image full screen, an interactive page in a
 * WebView - and the others wait with their still. Each has its title, its show, its description,
 * share and (an interactive page beside a video) "Open page" over the bottom.
 *
 * Opened from a show's or episode's grid (VerticalsSection) with the vertical's key, or by a link to
 * its feed page, https://play.spacify.se/play/verticals/<key> (MainActivity forwards those). The
 * feed is the vertical's episode's verticals, else its show's, newest first.
 */
class VerticalFeedActivity : ComponentActivity() {
    companion object {
        private const val EXTRA_KEY = "vertical_key"
        private const val EXTRA_TYPE = "node_type"
        private const val EXTRA_ID = "node_id"

        /** Opens the feed at the vertical [key] (its slug or id), from the grid of [type] [id] when known. */
        fun intent(context: Context, key: String, type: String? = null, id: String? = null): Intent =
            Intent(context, VerticalFeedActivity::class.java).apply {
                putExtra(EXTRA_KEY, key)
                type?.let { putExtra(EXTRA_TYPE, it) }
                id?.let { putExtra(EXTRA_ID, it) }
            }
    }

    private var player: SimpleExoPlayer? = null
    private var resumeOnStart = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val key = intent.getStringExtra(EXTRA_KEY) ?: SpacifyServiceProvider.verticalKey(intent.data?.toString())
        if (key == null) {
            finish()
            return
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.BLACK
        val exoPlayer = FastStart.simplePlayer(this).apply {
            // A vertical loops until the viewer swipes on.
            repeatMode = Player.REPEAT_MODE_ONE
        }
        player = exoPlayer
        setContent {
            VerticalFeedScreen(
                key = key,
                player = exoPlayer,
                onClose = { finish() },
                onShare = { share(it) },
                onOpenPage = { url -> startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        if (resumeOnStart) player?.play()
        resumeOnStart = false
    }

    override fun onStop() {
        super.onStop()
        val p = player ?: return
        resumeOnStart = p.playWhenReady
        p.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }

    private fun share(vertical: Vertical) {
        val url = vertical.shareUrl ?: return
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, vertical.title)
            putExtra(Intent.EXTRA_TEXT, url)
        }
        startActivity(Intent.createChooser(share, getString(R.string.share)))
    }
}

@Composable
private fun VerticalFeedScreen(
    key: String,
    player: SimpleExoPlayer,
    onClose: () -> Unit,
    onShare: (Vertical) -> Unit,
    onOpenPage: (String) -> Unit,
) {
    var feed by remember(key) { mutableStateOf<VerticalFeed?>(null) }
    var failed by remember(key) { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(key) {
        feed = withContext(Dispatchers.IO) {
            try {
                StadiusServices.show(context).getVerticalFeed(key)
            } catch (e: Exception) {
                null
            }
        }
        failed = feed == null
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        val current = feed
        when {
            current != null && current.items.isNotEmpty() -> Feed(current, player, onShare, onOpenPage)
            failed -> Text(
                text = stringResource(R.string.vertical_unavailable),
                color = Color.White,
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
            )
            else -> CircularProgressIndicator(color = Color.White, modifier = Modifier.align(Alignment.Center))
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.4f), CircleShape)
        ) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close), tint = Color.White)
        }
    }
}

@Composable
private fun Feed(feed: VerticalFeed, player: SimpleExoPlayer, onShare: (Vertical) -> Unit, onOpenPage: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val pagerState = rememberPagerState(initialPage = feed.startIndex) { feed.items.size }
    val settled = pagerState.settledPage
    var paused by remember { mutableStateOf(false) }

    // The vertical in view plays; swiping on to an image or a page stops the video.
    LaunchedEffect(settled, feed) {
        paused = false
        val vertical = feed.items.getOrNull(settled)
        val url = vertical?.videoUrl
        if (url != null) {
            val item = MediaItem.Builder().setUri(url).apply {
                if (url.contains(".m3u8")) setMimeType(MimeTypes.APPLICATION_M3U8)
            }.build()
            player.setMediaSource(FastStart.mediaSource(context, item))
            player.prepare()
            player.playWhenReady = true
        } else {
            player.stop()
            player.clearMediaItems()
        }
    }

    VerticalPager(state = pagerState, beyondViewportPageCount = 1, modifier = Modifier.fillMaxSize()) { page ->
        val vertical = feed.items[page]
        VerticalPage(
            vertical = vertical,
            active = page == settled,
            player = player,
            paused = paused && page == settled,
            onTogglePause = {
                if (vertical.videoUrl != null) {
                    paused = !paused
                    player.playWhenReady = !paused
                }
            },
            onShare = { onShare(vertical) },
            onOpenPage = onOpenPage,
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun VerticalPage(
    vertical: Vertical,
    active: Boolean,
    player: SimpleExoPlayer,
    paused: Boolean,
    onTogglePause: () -> Unit,
    onShare: () -> Unit,
    onOpenPage: (String) -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onTogglePause)
    ) {
        val still = vertical.pictureUrl ?: vertical.imageUrl
        if (still != null) {
            Image(
                painter = rememberImagePainter(still),
                contentDescription = null,
                contentScale = if (vertical.pictureUrl != null) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        when {
            active && vertical.videoUrl != null -> AndroidView(
                factory = { context ->
                    PlayerView(context).apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        setShutterBackgroundColor(AndroidColor.TRANSPARENT)
                        this.player = player
                    }
                },
                update = { view -> if (view.player !== player) view.player = player },
                modifier = Modifier.fillMaxSize()
            )
            active && vertical.isInteractive -> {
                val url = vertical.interactiveUrl!!
                var webView by remember { mutableStateOf<WebView?>(null) }
                DisposableEffect(url) {
                    onDispose { webView?.destroy() }
                }
                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                            setBackgroundColor(AndroidColor.BLACK)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            webViewClient = WebViewClient()
                            webChromeClient = WebChromeClient()
                            loadUrl(url)
                            webView = this
                        }
                    },
                    // Leave room for the caption so the page's own controls aren't covered.
                    modifier = Modifier.fillMaxSize().statusBarsPadding().padding(top = 56.dp, bottom = 120.dp).navigationBarsPadding()
                )
            }
        }

        if (paused) {
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.Center).size(72.dp)
            )
        }

        // Title, show and description over a scrim, the actions on the right.
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 12.dp, top = 32.dp, bottom = 20.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                vertical.showTitle?.let {
                    Text(it, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(vertical.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                vertical.description?.takeIf { it.isNotBlank() }?.let {
                    Text(it, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
                if (!vertical.isInteractive && vertical.interactiveUrl != null) {
                    Text(
                        text = stringResource(R.string.vertical_open_page),
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White)
                            .clickable { onOpenPage(vertical.interactiveUrl) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            if (vertical.shareUrl != null) {
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.padding(start = 8.dp).background(Color.Black.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(painterResource(R.drawable.outline_share_24), contentDescription = stringResource(R.string.share), tint = Color.White)
                }
            }
        }
    }
}
