package se.stadius.app.tv.tif

import android.content.ComponentName
import android.content.ContentProviderOperation
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.tv.TvContract
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import se.stadius.app.features.live.LiveAiring
import se.stadius.app.features.live.LiveChannel
import se.stadius.app.features.live.VirtualSchedule
import se.stadius.app.service.spacify.SpacifyApi
import se.stadius.app.tv.TvActivity
import java.util.concurrent.TimeUnit

/**
 * Puts Spacify's public virtual channels (public_play_channels()) into the system's TV provider
 * for [SpacePlayTvInputService], so they show in the TV's own live channels app and its guide:
 * one TvContract channel row per channel (matched by its uuid in COLUMN_INTERNAL_PROVIDER_ID,
 * tuned by its key in COLUMN_INTERNAL_PROVIDER_DATA) with the channel's square cover as its logo,
 * and one programme row per broadcast in the window public_play_channel() hands out (12 hours back
 * to two days ahead), laid out by [VirtualSchedule] exactly as the players air them. Breaks between
 * broadcasts stay gaps in the guide.
 *
 * Run by the setup activity and then periodically by [EpgSyncJobService].
 */
object EpgSync {
    private const val TAG = "SpacePlayEpg"
    private const val PREFS = "space_play_tif"
    private const val PREF_LOGO = "logo:"
    private const val HOUR_MS = 3_600_000.0

    /** This app's TV input, as the TV provider knows it. */
    fun inputId(context: Context): String =
        TvContract.buildInputId(ComponentName(context, SpacePlayTvInputService::class.java))

    /** Whether the TV has a TV provider at all (phones don't). */
    fun hasTvProvider(context: Context): Boolean =
        context.packageManager.resolveContentProvider(TvContract.AUTHORITY, 0) != null

    /**
     * Fetches the channels and writes them and their programmes; returns how many channels the
     * input now has. Throws when the channels can't be loaded, so nothing is removed on a bad
     * connection.
     */
    suspend fun sync(context: Context): Int = withContext(Dispatchers.IO) {
        val app = context.applicationContext
        val channels = SpacifyApi(app).publicPlayChannels()
            .mapNotNull { VirtualSchedule.parseChannel(it) }
            .sortedWith(compareBy<LiveChannel>({ it.number ?: Int.MAX_VALUE }, { it.name.lowercase() }))
        val rows = writeChannels(app, channels)
        val nowMs = System.currentTimeMillis().toDouble()
        for (channel in channels) {
            val channelUri = rows[channel.id] ?: continue
            try {
                writePrograms(app, channelUri, VirtualSchedule.timeline(channel, nowMs - 12 * HOUR_MS, nowMs + 48 * HOUR_MS))
                writeLogo(app, channelUri, channel)
            } catch (e: Exception) {
                Log.w(TAG, "Couldn't write ${channel.name}'s guide", e)
            }
        }
        rows.size
    }

    /** The channel number the guide shows: its own, else after every numbered one. */
    private fun displayNumbers(channels: List<LiveChannel>): Map<String, String> {
        val taken = channels.mapNotNull { it.number }.toMutableSet()
        var next = (taken.maxOrNull() ?: 0) + 1
        return channels.associate { channel ->
            channel.id to (channel.number ?: next.also { taken.add(it); next += 1 }).toString()
        }
    }

    /** Inserts, updates and removes this input's channel rows; returns each channel's row by its uuid. */
    private fun writeChannels(context: Context, channels: List<LiveChannel>): Map<String, Uri> {
        val resolver = context.contentResolver
        val inputId = inputId(context)
        val existing = mutableMapOf<String, Long>()
        resolver.query(
            TvContract.buildChannelsUriForInput(inputId),
            arrayOf(TvContract.Channels._ID, TvContract.Channels.COLUMN_INTERNAL_PROVIDER_ID),
            null, null, null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val providerId = cursor.getString(1)
                if (providerId == null || existing.containsKey(providerId)) {
                    // A row we can't match (or a duplicate) is stale.
                    resolver.delete(TvContract.buildChannelUri(cursor.getLong(0)), null, null)
                } else {
                    existing[providerId] = cursor.getLong(0)
                }
            }
        }

        val numbers = displayNumbers(channels)
        val appLink = Intent(context, TvActivity::class.java).toUri(Intent.URI_INTENT_SCHEME)
        val rows = linkedMapOf<String, Uri>()
        for (channel in channels) {
            val values = ContentValues().apply {
                put(TvContract.Channels.COLUMN_INPUT_ID, inputId)
                put(TvContract.Channels.COLUMN_INTERNAL_PROVIDER_ID, channel.id)
                put(TvContract.Channels.COLUMN_INTERNAL_PROVIDER_DATA, channel.key.toByteArray(Charsets.UTF_8))
                put(TvContract.Channels.COLUMN_DISPLAY_NUMBER, numbers[channel.id])
                put(TvContract.Channels.COLUMN_DISPLAY_NAME, channel.name)
                put(TvContract.Channels.COLUMN_DESCRIPTION, channel.description)
                put(TvContract.Channels.COLUMN_TYPE, TvContract.Channels.TYPE_OTHER)
                put(TvContract.Channels.COLUMN_SERVICE_TYPE, TvContract.Channels.SERVICE_TYPE_AUDIO_VIDEO)
                put(TvContract.Channels.COLUMN_VIDEO_FORMAT, TvContract.Channels.VIDEO_FORMAT_1080P)
                // Unique per channel within the input, as broadcast ids are.
                put(TvContract.Channels.COLUMN_ORIGINAL_NETWORK_ID, channel.id.hashCode() and 0xFFFF)
                put(TvContract.Channels.COLUMN_SERVICE_ID, channel.id.hashCode() ushr 16)
                put(TvContract.Channels.COLUMN_SEARCHABLE, 1)
                // Never COLUMN_BROWSABLE (or COLUMN_LOCKED): only the system may set them, and the TV
                // provider refuses the whole insert with a SecurityException when an input does. The
                // live channels app makes new channels browsable itself after the setup.
                // "Open Space Play" in the live channels app's menu for this channel.
                put(TvContract.Channels.COLUMN_APP_LINK_INTENT_URI, appLink)
            }
            val rowId = existing.remove(channel.id)
            if (rowId != null) {
                val uri = TvContract.buildChannelUri(rowId)
                resolver.update(uri, values, null, null)
                rows[channel.id] = uri
            } else {
                resolver.insert(TvContract.Channels.CONTENT_URI, values)?.let { rows[channel.id] = it }
            }
        }
        // Channels that are no longer public (their programmes go with them).
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        for ((providerId, rowId) in existing) {
            resolver.delete(TvContract.buildChannelUri(rowId), null, null)
            prefs.remove(PREF_LOGO + providerId)
        }
        prefs.apply()
        return rows
    }

    /** Replaces the channel's programmes with [airings]. */
    private fun writePrograms(context: Context, channelUri: Uri, airings: List<LiveAiring>) {
        val channelId = ContentUris.parseId(channelUri)
        val ops = ArrayList<ContentProviderOperation>()
        ops.add(ContentProviderOperation.newDelete(TvContract.buildProgramsUriForChannel(channelUri)).build())
        for (airing in airings) {
            val show = airing.item.showTitle?.takeIf { it.isNotBlank() && it != airing.title }
            ops.add(
                ContentProviderOperation.newInsert(TvContract.Programs.CONTENT_URI)
                    .withValue(TvContract.Programs.COLUMN_CHANNEL_ID, channelId)
                    .withValue(TvContract.Programs.COLUMN_TITLE, show ?: airing.title)
                    .withValue(TvContract.Programs.COLUMN_EPISODE_TITLE, if (show != null) airing.title else null)
                    .withValue(TvContract.Programs.COLUMN_START_TIME_UTC_MILLIS, airing.startMs.toLong())
                    .withValue(TvContract.Programs.COLUMN_END_TIME_UTC_MILLIS, airing.endMs.toLong())
                    .withValue(TvContract.Programs.COLUMN_POSTER_ART_URI, airing.item.imageUrl)
                    .withValue(TvContract.Programs.COLUMN_THUMBNAIL_URI, airing.item.imageUrl)
                    .withValue(TvContract.Programs.COLUMN_INTERNAL_PROVIDER_DATA, airing.key.toByteArray(Charsets.UTF_8))
                    .build()
            )
        }
        // The TV provider caps a batch's size, so write big schedules in parts after the delete.
        ops.chunked(200).forEach { context.contentResolver.applyBatch(TvContract.AUTHORITY, ArrayList(it)) }
    }

    /** Writes the channel's logo (its square cover) when it changed since the last sync. */
    private fun writeLogo(context: Context, channelUri: Uri, channel: LiveChannel) {
        val url = channel.interstitial.logoUrl ?: channel.imageUrl ?: return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val pref = PREF_LOGO + channel.id
        if (prefs.getString(pref, null) == "$url#$channelUri") return
        val bytes = http.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) return
            response.body?.bytes() ?: return
        }
        context.contentResolver.openOutputStream(TvContract.buildChannelLogoUri(channelUri))?.use { it.write(bytes) } ?: return
        prefs.edit().putString(pref, "$url#$channelUri").apply()
    }

    private val http by lazy {
        OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS).build()
    }
}
