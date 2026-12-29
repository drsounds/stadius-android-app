package se.stadius.app.features.player

import android.content.Context
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.Util

/**
 * Player settings for a fast start and fast seeks on Mux's HLS streams, the way the big VOD apps
 * do it: start on a modest rendition after a short buffer, then climb as soon as the network
 * shows it can take more.
 *
 * Media3 ExoPlayer's defaults are tuned for not rebuffering, not for starting quickly: it waits for 2.5 s
 * of media before it starts (5 s after a stall), starts on whatever its country table guesses the
 * network can do (often Mux's 1080p, a few MB per segment), takes 10 s before it moves up a
 * rendition, and throws away everything behind the playhead, so a seek back downloads it again.
 *
 * Every player in the app builds its player, its track selector and its HLS sources here, so they
 * share one bandwidth estimate: the second video in a session starts at what the first one measured.
 */
object FastStart {
    /**
     * What the first segment of the first video in a session is picked for, in bits per second,
     * before there is a measurement. 1.2 Mbit/s (with ExoPlayer's 0.7 safety factor) lands on Mux's
     * 480p/540p rendition: a segment of a few hundred kB, so the picture comes up in well under a
     * second on any usable network, and the next segments climb to 720p/1080p.
     */
    private const val INITIAL_BITRATE_ESTIMATE = 1_200_000L

    /** Start (and play on after a seek) once this much is buffered. */
    private const val BUFFER_FOR_PLAYBACK_MS = 1_000

    /** Play on after a stall once this much is buffered (ExoPlayer: 5 s). */
    private const val BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 2_000

    /** Keep buffering ahead until this much is there, and never more than the max. */
    private const val MIN_BUFFER_MS = 30_000
    private const val MAX_BUFFER_MS = 50_000

    /** What stays buffered behind the playhead, so a short seek back plays at once. */
    private const val BACK_BUFFER_MS = 30_000

    /** How much must be buffered before the player moves up a rendition (ExoPlayer: 10 s). */
    private const val MIN_DURATION_FOR_QUALITY_INCREASE_MS = 4_000

    private var bandwidthMeter: DefaultBandwidthMeter? = null

    /** The app's one bandwidth meter, so the estimate carries from video to video. */
    @Synchronized
    fun bandwidthMeter(context: Context): DefaultBandwidthMeter =
        bandwidthMeter ?: DefaultBandwidthMeter.Builder(context.applicationContext)
            .setInitialBitrateEstimate(INITIAL_BITRATE_ESTIMATE)
            .build()
            .also { bandwidthMeter = it }

    fun loadControl(): LoadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            MIN_BUFFER_MS,
            MAX_BUFFER_MS,
            BUFFER_FOR_PLAYBACK_MS,
            BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS
        )
        .setBackBuffer(BACK_BUFFER_MS, true)
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()

    /** A track selector that moves up a rendition after 4 s of buffer instead of 10. */
    fun trackSelector(context: Context): DefaultTrackSelector = DefaultTrackSelector(
        context,
        AdaptiveTrackSelection.Factory(
            MIN_DURATION_FOR_QUALITY_INCREASE_MS,
            AdaptiveTrackSelection.DEFAULT_MAX_DURATION_FOR_QUALITY_DECREASE_MS,
            AdaptiveTrackSelection.DEFAULT_MIN_DURATION_TO_RETAIN_AFTER_DISCARD_MS,
            AdaptiveTrackSelection.DEFAULT_BANDWIDTH_FRACTION
        )
    )

    /**
     * A player with the settings above (and [trackSelector], unless one is given). Seeks land on
     * the keyframe nearest the target ([SeekParameters.CLOSEST_SYNC]), so playback goes on from the
     * start of a segment instead of decoding up to the exact frame: what VOD apps do when you scrub.
     */
    fun newPlayer(context: Context, selector: DefaultTrackSelector = trackSelector(context)): ExoPlayer =
        configure(ExoPlayer.Builder(context), context, selector)
            .setSeekParameters(SeekParameters.CLOSEST_SYNC)
            .build()

    /** The same settings on an [ExoPlayer.Builder] that the caller goes on configuring. */
    fun configure(
        builder: ExoPlayer.Builder,
        context: Context,
        selector: DefaultTrackSelector = trackSelector(context)
    ): ExoPlayer.Builder = builder
        .setTrackSelector(selector)
        .setLoadControl(loadControl())
        .setBandwidthMeter(bandwidthMeter(context))

    /**
     * Where the players download from. No transfer listener here: the player hands its bandwidth
     * meter to the source itself, and a second one would count every byte twice.
     */
    fun dataSourceFactory(context: Context): DataSource.Factory =
        DefaultDataSource.Factory(
            context,
            DefaultHttpDataSource.Factory().setUserAgent(Util.getUserAgent(context, "Skyloft"))
        )

    /**
     * HLS sources prepared from the master playlist alone (Mux lists every rendition's codecs and
     * resolution there), instead of downloading a first segment to find the tracks. Media3's
     * default; said here so it stays on.
     */
    fun hlsFactory(context: Context): HlsMediaSource.Factory =
        HlsMediaSource.Factory(dataSourceFactory(context))
            .setAllowChunklessPreparation(true)

    /** A source for [item]: an HLS one as above when it's HLS, else ExoPlayer's default. */
    fun mediaSource(context: Context, item: MediaItem): MediaSource {
        val config = item.localConfiguration
        val hls = config?.mimeType == MimeTypes.APPLICATION_M3U8 ||
            config?.uri?.toString()?.contains(".m3u8") == true
        return if (hls) hlsFactory(context).createMediaSource(item)
        else DefaultMediaSourceFactory(dataSourceFactory(context)).createMediaSource(item)
    }
}
