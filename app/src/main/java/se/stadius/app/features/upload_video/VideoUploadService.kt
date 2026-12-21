package se.stadius.app.features.upload_video

import se.stadius.app.deeplink.DeepLink
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.deeplink.SpacifyServiceProvider
import se.stadius.app.service.SpacifyStadiusService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.IBinder
import android.provider.OpenableColumns
import android.util.Log
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import ru.gildor.coroutines.okhttp.await
import se.stadius.app.MainActivity
import se.stadius.app.R
import se.stadius.app.service.spacify.SpacifyApi
import se.stadius.app.service.spacify.SpacifyApiException
import se.stadius.app.service.spacify.SpacifySites
import se.stadius.app.service.spacify.SpacifyAuth
import se.stadius.app.service.spacify.str
import se.stadius.app.service.spacify.timestampJson
import java.util.Date
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Uploads a video to Spacify as a foreground service, so it carries on when
 * the user leaves the app (Space Play's "+" › "Upload video"):
 *
 *  1. asks Spacify for a Mux direct upload (the content app's
 *     create_video_upload function, through the app router, with the user's
 *     OAuth token - scope videos:write). Mux's credentials never reach the
 *     device. Nothing is burned into the video: the players draw the bug over
 *     its picture (PlayBug), and it keeps its aspect ratio;
 *  2. PUTs the file straight to Mux, showing its progress in the notification;
 *  3. registers it (register_video), which saves it as one of the user's
 *     videos, with covers made from Mux's thumbnail.
 *
 * Uploads started while one is running wait their turn.
 */
class VideoUploadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val queue = Mutex()
    private var pending = 0
    private var current: Job? = null
    private lateinit var api: SpacifyApi
    private lateinit var notifications: NotificationManager

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        api = SpacifyApi(applicationContext)
        notifications = getSystemService(NotificationManager::class.java)
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.upload_video_channel), NotificationManager.IMPORTANCE_LOW)
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            current?.cancel()
            return START_NOT_STICKY
        }
        val uri = intent?.data
        val title = intent?.getStringExtra(EXTRA_TITLE)?.trim()
        val details = UploadDetails(
            description = intent?.getStringExtra(EXTRA_DESCRIPTION),
            showId = intent?.getStringExtra(EXTRA_SHOW_ID),
            seasonId = intent?.getStringExtra(EXTRA_SEASON_ID),
            publishedAt = intent?.getLongExtra(EXTRA_PUBLISHED_AT, -1L)?.takeIf { it >= 0 }?.let { Date(it) },
            unpublishedAt = intent?.getLongExtra(EXTRA_UNPUBLISHED_AT, -1L)?.takeIf { it >= 0 }?.let { Date(it) },
        )
        startForeground(
            ONGOING_ID,
            progressNotification(title ?: getString(R.string.upload_video), null),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
        if (uri == null || title.isNullOrEmpty()) {
            if (pending == 0) stopSelf(startId)
            return START_NOT_STICKY
        }
        pending++
        scope.launch {
            queue.withLock {
                val job = launch { upload(uri, title, details) }
                current = job
                job.join()
                current = null
            }
            withContext(Dispatchers.Main) {
                pending--
                if (pending == 0) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun upload(uri: Uri, title: String, details: UploadDetails) {
        val resultId = RESULT_ID_BASE + (uri.hashCode() and 0xffff)
        try {
            notifications.notify(ONGOING_ID, progressNotification(title, null))
            val size = fileSize(uri)

            val upload = api.callFunction("content", "create_video_upload", JsonObject())
                ?.takeIf { it.isJsonObject }?.asJsonObject
                ?: throw SpacifyApiException(401, "Signed out")
            val uploadId = upload.str("upload_id") ?: throw IOException("No upload id")
            val uploadUrl = upload.str("upload_url") ?: throw IOException("No upload URL")

            put(uploadUrl, uri, size) { sent ->
                if (size > 0) notifications.notify(ONGOING_ID, progressNotification(title, (sent * 100 / size).toInt().coerceAtMost(100)))
            }

            notifications.notify(ONGOING_ID, progressNotification(title, 100))
            // A standalone video, or with a show (and season) an episode of it,
            // published from/until the dates picked (the server enforces them).
            val video = api.callFunction("content", "register_video", JsonObject().apply {
                addProperty("upload_id", uploadId)
                addProperty("title", title)
                details.description?.takeIf { it.isNotBlank() }?.let { addProperty("description", it) }
                details.showId?.let { addProperty("show_id", it) }
                details.seasonId?.let { addProperty("season_id", it) }
                details.publishedAt?.let { add("published_at", timestampJson(it)) }
                details.unpublishedAt?.let { add("unpublished_at", timestampJson(it)) }
            })?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(401, "Signed out")

            // The new video's or episode's page (https://play.spacify.se/play/videos/<slug>
            // or /play/episodes/<slug>), opened by the notification, and right away if the app is open.
            val isEpisode = video.str("type") == "episode"
            // An editor's standalone video goes on the site (an episode follows its show).
            if (!isEpisode) video.str("id")?.let { SpacifySites.putOnSite(this@VideoUploadService, "spacify:video:$it") }
            val link = video.str("id")?.let {
                DeepLink(SpacifyStadiusService.ID, DeepLinks.TYPE_EPISODE, if (isEpisode) it else SpacifyStadiusService.VIDEO_PREFIX + it)
            }
            val pageUrl = (video.str("slug") ?: video.str("id"))?.let {
                if (isEpisode) SpacifyServiceProvider.episodeUrl(it) else SpacifyServiceProvider.videoUrl(it)
            }
            notifications.notify(resultId, resultNotification(title, getString(R.string.upload_video_done), pageUrl))
            link?.let { VideoUploads.uploaded.tryEmit(it.route) }
        } catch (e: kotlinx.coroutines.CancellationException) {
            notifications.notify(resultId, resultNotification(title, getString(R.string.upload_video_cancelled)))
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Upload of $uri failed", e)
            val message = when ((e as? SpacifyApiException)?.status) {
                401 -> getString(R.string.upload_video_signed_out)
                403 -> {
                    // The sign-in predates the videos:write scope (or it was taken back).
                    SpacifyAuth.forgetScopes(applicationContext)
                    getString(R.string.upload_video_needs_permission)
                }
                else -> getString(R.string.upload_video_failed)
            }
            notifications.notify(resultId, resultNotification(title, message))
        }
    }

    /** PUTs the file at [uri] to Mux's [url], calling [onProgress] with the bytes sent so far. */
    private suspend fun put(url: String, uri: Uri, size: Long, onProgress: (Long) -> Unit) = withContext(Dispatchers.IO) {
        val body = object : RequestBody() {
            override fun contentType(): MediaType? = contentResolver.getType(uri)?.toMediaTypeOrNull()
            override fun contentLength(): Long = if (size > 0) size else -1
            override fun writeTo(sink: BufferedSink) {
                val input = contentResolver.openInputStream(uri) ?: throw IOException("Can't read $uri")
                input.use { stream ->
                    val buffer = ByteArray(256 * 1024)
                    var sent = 0L
                    var lastPercent = -1L
                    while (true) {
                        val read = stream.read(buffer)
                        if (read < 0) break
                        sink.write(buffer, 0, read)
                        sent += read
                        // At most one notification update per percent.
                        val percent = if (size > 0) sent * 100 / size else -1
                        if (percent != lastPercent) {
                            lastPercent = percent
                            onProgress(sent)
                        }
                    }
                }
            }
        }
        // Mux's upload host; no Spacify token goes along.
        val http = api.http.newBuilder()
            .writeTimeout(5, TimeUnit.MINUTES)
            .readTimeout(5, TimeUnit.MINUTES)
            .build()
        // await() cancels the call when the upload is cancelled.
        http.newCall(Request.Builder().url(url).put(body).build()).await().use { response ->
            if (!response.isSuccessful) throw IOException("Mux answered ${response.code}")
        }
    }

    private fun fileSize(uri: Uri): Long =
        contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else -1L
        } ?: -1L

    private fun openAppIntent(): PendingIntent = PendingIntent.getActivity(
        this, 0,
        Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE
    )

    /** Opens [url] (a video's Play page) in the app. */
    private fun openPageIntent(url: String): PendingIntent = PendingIntent.getActivity(
        this, url.hashCode(),
        Intent(Intent.ACTION_VIEW, Uri.parse(url), this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    private fun progressNotification(title: String, percent: Int?): Notification {
        val cancel = PendingIntent.getService(
            this, 1,
            Intent(this, VideoUploadService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_status)
            .setContentTitle(getString(R.string.upload_video_uploading, title))
            .setContentIntent(openAppIntent())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(100, percent ?: 0, percent == null)
            .addAction(Notification.Action.Builder(null, getString(R.string.cancel_upload), cancel).build())
            .build()
    }

    private fun resultNotification(title: String, text: String, pageUrl: String? = null): Notification =
        Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_status)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pageUrl?.let { openPageIntent(it) } ?: openAppIntent())
            .setAutoCancel(true)
            .build()

    companion object {
        private const val TAG = "VideoUploadService"
        private const val CHANNEL_ID = "video_uploads"
        private const val ONGOING_ID = 7301
        private const val RESULT_ID_BASE = 7400
        private const val EXTRA_TITLE = "title"
        private const val ACTION_CANCEL = "se.stadius.app.action.CANCEL_VIDEO_UPLOAD"

        private const val EXTRA_DESCRIPTION = "description"
        private const val EXTRA_SHOW_ID = "show_id"
        private const val EXTRA_SEASON_ID = "season_id"
        private const val EXTRA_PUBLISHED_AT = "published_at"
        private const val EXTRA_UNPUBLISHED_AT = "unpublished_at"

        /**
         * Starts uploading the video at [uri] as [title], with [details] (a
         * show and season to make it an episode of, and its publish window).
         * Call it while the app is in the foreground.
         */
        fun start(context: Context, uri: Uri, title: String, details: UploadDetails = UploadDetails()) {
            val intent = Intent(context, VideoUploadService::class.java)
                .setData(uri)
                .putExtra(EXTRA_TITLE, title)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            details.description?.let { intent.putExtra(EXTRA_DESCRIPTION, it) }
            details.showId?.let { intent.putExtra(EXTRA_SHOW_ID, it) }
            details.seasonId?.let { intent.putExtra(EXTRA_SEASON_ID, it) }
            details.publishedAt?.let { intent.putExtra(EXTRA_PUBLISHED_AT, it.time) }
            details.unpublishedAt?.let { intent.putExtra(EXTRA_UNPUBLISHED_AT, it.time) }
            context.startForegroundService(intent)
        }
    }
}

/** What an upload becomes besides its file and title: see [VideoUploadService.start]. */
data class UploadDetails(
    val description: String? = null,
    /** Make it an episode of this show (else a standalone video)… */
    val showId: String? = null,
    /** …in this season of it. */
    val seasonId: String? = null,
    /** When it can first be watched (null: right away). */
    val publishedAt: Date? = null,
    /** When it can no longer be watched (null: never). */
    val unpublishedAt: Date? = null,
)
