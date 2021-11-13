package se.stadius.app.features.storylet

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import se.stadius.app.models.StoryletObject
import se.stadius.app.models.StoryletSegment
import android.view.InputDevice

import android.view.MotionEvent

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import java.net.URL


internal class AutoPlayVideoWebViewClient : WebViewClient() {
    override fun onPageFinished(view: WebView, url: String) {
        super.onPageFinished(view, url)
        // mimic onClick() event on the center of the WebView
        val delta: Long = 100
        val downTime = SystemClock.uptimeMillis()
        val x = (view.left + view.width / 2).toFloat()
        val y = (view.top + view.height / 2).toFloat()
        val tapDownEvent =
            MotionEvent.obtain(downTime, downTime + delta, MotionEvent.ACTION_DOWN, x, y, 0)
        tapDownEvent.source = InputDevice.SOURCE_CLASS_POINTER
        val tapUpEvent =
            MotionEvent.obtain(downTime, downTime + delta + 2, MotionEvent.ACTION_UP, x, y, 0)
        tapUpEvent.source = InputDevice.SOURCE_CLASS_POINTER
        view.dispatchTouchEvent(tapDownEvent)
        view.dispatchTouchEvent(tapUpEvent)
    }
}

@SuppressLint("SetJavaScriptEnabled", "UnrememberedMutableState")
@Composable
fun YouTubeStoryletObjectView(
    navController: NavController,
    storyletObject: StoryletObject,
    isCurrent: Boolean,
    onObjectFinished: () -> Unit
) {
    val context = LocalContext.current
    var youTubePlayer by mutableStateOf<YouTubePlayer?>(null)
    AndroidView(factory = {
        YouTubePlayerView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            class YTPlayerListener : YouTubePlayerListener {
                override fun onApiChange(youTubePlayer: YouTubePlayer) {
                }

                override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
                }

                override fun onError(
                    youTubePlayer: YouTubePlayer,
                    error: PlayerConstants.PlayerError
                ) {
                }

                override fun onPlaybackQualityChange(
                    youTubePlayer: YouTubePlayer,
                    playbackQuality: PlayerConstants.PlaybackQuality
                ) {
                }

                override fun onPlaybackRateChange(
                    youTubePlayer: YouTubePlayer,
                    playbackRate: PlayerConstants.PlaybackRate
                ) {
                }

                override fun onReady(youTubePlayer: YouTubePlayer) {
                }

                override fun onStateChange(
                    youTubePlayer: YouTubePlayer,
                    state: PlayerConstants.PlayerState
                ) {
                   if (state == PlayerConstants.PlayerState.ENDED) {
                       onObjectFinished()
                   }
                }

                override fun onVideoDuration(youTubePlayer: YouTubePlayer, duration: Float) {
                }

                override fun onVideoId(youTubePlayer: YouTubePlayer, videoId: String) {
                }

                override fun onVideoLoadedFraction(
                    youTubePlayer: YouTubePlayer,
                    loadedFraction: Float
                ) {

                }

            }
            class YTCallback(storyletObject: StoryletObject) : YouTubePlayerCallback {
                override fun onYouTubePlayer (_youTubePlayer: YouTubePlayer) {
                    if (storyletObject.url != null) {
                        val url = URL(storyletObject.url!!)
                        val id = url.path.split('/').last()
                        _youTubePlayer.loadVideo(id, 0f)
                        youTubePlayer = _youTubePlayer
                        _youTubePlayer.addListener(YTPlayerListener())
                    }
                }
            }
            getYouTubePlayerWhenReady (youTubePlayerCallback = YTCallback(storyletObject))
            (storyletObject.url!! + "?autoPlay=true&jsplayerapi=1")

        }
    }, modifier = Modifier.fillMaxSize(1f))
}