package se.stadius.app.features.player

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

// The YouTube player is android-youtube-player (MIT), which hosts the
// official IFrame Player API in a WebView. Natively extracting streams and
// playing them in ExoPlayer instead was ruled out: the maintained extractors
// (NewPipeExtractor, youtubedl-android, ...) are GPL, YouTube's API terms
// forbid playing content outside its player, Play removes apps that do, and
// YouTube's PO-token/SABR changes break those extractors regularly anyway.
//
// The IFrame API can no longer hide the title bar, the "More videos" pause
// overlay or the end screen through player parameters (showinfo and
// modestbranding are gone, and rel=0 only narrows suggestions to the same
// channel), and the parent page can't style the cross-origin youtube.com
// iframe. A WebView document-start script can, though: it runs in every frame
// whose origin matches, the embed iframe included.
object YouTubePlayerChrome {
    private val YOUTUBE_ORIGINS = setOf(
        "https://www.youtube.com",
        "https://www.youtube-nocookie.com"
    )

    // The YouTube watermark (.ytp-watermark) is deliberately left visible:
    // YouTube's API policies require attribution in the embedded player.
    private val HIDDEN_SELECTORS = listOf(
        // Title, channel avatar, "Watch later"/"Share" row at the top
        ".ytp-chrome-top",
        ".ytp-gradient-top",
        ".ytp-show-cards-title",
        ".ytp-title",
        // "More videos" shelf shown while paused
        ".ytp-pause-overlay",
        ".ytp-pause-overlay-container",
        // End screen recommendations, autoplay countdown and creator end cards
        ".html5-endscreen",
        ".ytp-endscreen-content",
        ".videowall-endscreen",
        ".ytp-autonav-endscreen",
        ".ytp-ce-element",
        // Info cards, channel branding, annotations and suggested actions
        ".ytp-cards-button",
        ".ytp-cards-teaser",
        ".iv-branding",
        ".annotation",
        ".ytp-suggested-action",
        ".ytp-paid-content-overlay",
        // Share panel, context menu and the big play button (the app draws
        // its own transport controls)
        ".ytp-share-panel",
        ".ytp-contextmenu",
        ".ytp-large-play-button",
        // Suggestions shown when a video fails to play
        ".ytp-related-on-error-overlay"
    )

    private val HIDE_CHROME_SCRIPT = run {
        val css = HIDDEN_SELECTORS.joinToString(",") + "{display:none !important;}"
        // The DOM may not exist yet at document start, so retry until there's
        // somewhere to attach the stylesheet.
        """
        (function() {
          var css = '$css';
          function attach() {
            var root = document.head || document.documentElement;
            if (!root) return false;
            var style = document.createElement('style');
            style.textContent = css;
            root.appendChild(style);
            return true;
          }
          if (!attach()) {
            new MutationObserver(function(_, observer) {
              if (attach()) observer.disconnect();
            }).observe(document, { childList: true, subtree: true });
          }
        })();
        """.trimIndent()
    }

    fun playerOptions(context: Context): IFramePlayerOptions =
        IFramePlayerOptions.Builder(context)
            .controls(0)
            // Keep end-of-video suggestions to the same channel on WebViews
            // where the stylesheet can't be injected.
            .rel(0)
            .ivLoadPolicy(3)
            .fullscreen(0)
            .build()

    // Must run before YouTubePlayerView.initialize(): document-start scripts
    // only apply to frames that begin loading after they're added. A no-op on
    // WebViews too old to support it, which is why callers should also hide
    // the player view once the video ends.
    fun hideYouTubeChrome(youTubePlayerView: YouTubePlayerView) {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            return
        }
        val webView = findWebView(youTubePlayerView) ?: return
        WebViewCompat.addDocumentStartJavaScript(webView, HIDE_CHROME_SCRIPT, YOUTUBE_ORIGINS)
    }

    // android-youtube-player keeps its WebView internal, but creates it (and
    // adds it to the view hierarchy) in YouTubePlayerView's constructor.
    private fun findWebView(view: View): WebView? {
        if (view is WebView) return view
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                findWebView(view.getChildAt(i))?.let { return it }
            }
        }
        return null
    }
}
