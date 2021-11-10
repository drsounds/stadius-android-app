package se.stadius.app.service

import android.content.Intent

import android.os.IBinder

import android.os.Binder

import javax.sound.midi.Track

import android.media.AudioManager

import android.os.Parcel

import android.content.ComponentName

import android.os.Messenger

import android.content.ContentValues

import android.database.sqlite.SQLiteDatabase

import android.app.Service.START_NOT_STICKY

import android.R

import android.app.PendingIntent

import android.widget.Toast

import android.graphics.drawable.Drawable

import android.os.AsyncTask

import android.graphics.drawable.BitmapDrawable

import android.graphics.BitmapFactory

import android.graphics.Bitmap
import android.media.AudioManager.OnAudioFocusChangeListener

import android.os.Parcelable
import java.lang.Exception
import java.util.*
import kotlin.collections.ArrayList


/**
 * Created by alecca on 2015-06-20.
 */
class RadioflowService : Service(), Parcelable {
    private var mAudioManager: AudioManager? = null
    fun enqueueTrack(track: javax.sound.midi.Track?) {
        mPlayContext.enqueueTrack(track)
    }

    interface ImageDownloadedHandler {
        fun onImageDownloaded(image: Drawable?)
    }

    val musicService: MusicService
        get() = RadioflowApplication.MusicService
    var radioflowExecutor: ScheduledThreadPoolExecutor? =
        Executors.newScheduledThreadPool(5) as ScheduledThreadPoolExecutor
    val currentTrack: javax.sound.midi.Track?
        get() = if (mPlayContext != null) {
            mPlayContext.getCurrentTrack()
        } else null

    fun onDestroy() {
        super.onDestroy()
    }

    fun onLowMemory() {
        super.onLowMemory()
    }

    fun onCreate() {}
    private fun configureRadioflow() {
        if (mAudioManager == null) {
            mAudioManager =
                this@RadioflowService.getSystemService(Context.AUDIO_SERVICE) as AudioManager?
        }
        RadioflowApplication.SpokenService.setRadioflowService(this@RadioflowService)
        RadioflowApplication.MusicService.setRadioflowService(this@RadioflowService)
        RadioflowApplication.MusicService.setLoginEventHandler(object : LoginEventHandler() {
            fun loggedIn() {
                val intent = Intent("se.radioflow.radioflow.LOGGED_IN")
                sendBroadcast(intent)
            }
        })
        RadioflowApplication.SpokenService.setPlaybackEventListener(object :
            PlaybackEventListener() {
            fun onPlaybackStarted(track: javax.sound.midi.Track?) {
                mCurrentTrack = track
                var intent = Intent("se.radioflow.radioflow.TRACK_CHANGED")
                intent.putExtra("track", track)
                intent.putExtra("playlist", currentPlaylistStatic)
                intent.putExtra("state", PLAYING)
                sendBroadcast(intent)
                intent = Intent("se.radioflow.radioflow.TRACK_STATE_CHANGED")
                intent.putExtra("track", track)
                intent.putExtra("state", PLAYING)
                sendBroadcast(intent)
            }

            fun onPlaybackEnded(track: javax.sound.midi.Track?) {
                if (mPlayContext != null) {
                    mPlayContext.playNext()
                } else {
                    val intent = Intent("se.radioflow.radioflow.TRACK_ENDED")
                    intent.putExtra("track", track)
                    sendBroadcast(intent)
                    Log.v("RadioflowService", "mPlayContext null")
                    Log.e("RadioflowService", "mPlayContext null")
                }
            }

            fun onPlaybackPaused(track: javax.sound.midi.Track?) {
                val intent = Intent("se.radioflow.radioflow.TRACK_STATE_CHANGED")
                intent.putExtra("track", track)
                intent.putExtra("state", PAUSED)
                sendBroadcast(intent)
            }

            fun onPositionChanged(track: javax.sound.midi.Track?, position: Long, duration: Long) {
                val intent = Intent("se.radioflow.radioflow.TRACK_POSITION_CHANGED")
                intent.putExtra("track", track)
                intent.putExtra("position", position)
                intent.putExtra("duration", duration)
                sendBroadcast(intent)
            }

            fun musicServiceInitialized() {}
        })
        RadioflowApplication.MusicService.setPlaybackEventListener(object :
            PlaybackEventListener() {
            fun onPlaybackStarted(track: javax.sound.midi.Track?) {
                mCurrentTrack = track
                var intent = Intent("se.radioflow.radioflow.TRACK_CHANGED")
                intent.putExtra("track", track)
                intent.putExtra("playlist", currentPlaylistStatic)
                sendBroadcast(intent)
                intent = Intent("se.radioflow.radioflow.TRACK_STATE_CHANGED")
                intent.putExtra("track", track)
                intent.putExtra("state", PLAYING)
                sendBroadcast(intent)
            }

            fun onPlaybackEnded(track: javax.sound.midi.Track?) {
                if (mPlayContext != null) {
                    mPlayContext.playNext()
                } else {
                    val intent = Intent("se.radioflow.radioflow.TRACK_ENDED")
                    intent.putExtra("track", track)
                    sendBroadcast(intent)
                    val t: Toast = Toast.makeText(
                        this@RadioflowService,
                        "mPlayContext null",
                        Toast.LENGTH_LONG
                    )
                    t.show()
                    Log.e("RadioflowService", "mPlayContext null")
                }
            }

            fun onPlaybackPaused(track: javax.sound.midi.Track?) {
                var intent = Intent("se.radioflow.radioflow.TRACK_PAUSED")
                intent.putExtra("track", track)
                sendBroadcast(intent)
                intent = Intent("se.radioflow.radioflow.TRACK_STATE_CHANGED")
                intent.putExtra("track", track)
                intent.putExtra("state", PAUSED)
                sendBroadcast(intent)
            }

            fun onPositionChanged(track: javax.sound.midi.Track?, position: Long, duration: Long) {
                val intent = Intent("se.radioflow.radioflow.TRACK_POSITION_CHANGED")
                intent.putExtra("track", track)
                intent.putExtra("position", position)
                intent.putExtra("duration", duration)
                sendBroadcast(intent)
            }

            fun musicServiceInitialized() {}
        })
    }

    fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        configureRadioflow()
        val t: Toast = Toast.makeText(this, "Service started", Toast.LENGTH_LONG)
        t.show()
        val notification = Notification(
            R.drawable.ic_status, getText(R.string.ticker_text),
            System.currentTimeMillis()
        )
        val notificationIntent = Intent(this, PlayerActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0)
        notification.setLatestEventInfo(
            this, getText(R.string.notification_title),
            getText(R.string.notification_message), pendingIntent
        )
        startForeground(121, notification)
        RadioflowApplication.Service = this
        mPlayContext = PlayContext(this)
        isRunning = true
        return START_NOT_STICKY
    }

    var mLastEpisodeURL: String? = ""
    var mMashcastTask = Runnable {
        Log.v("RadioflowService", "Checking podcasts")
        var now: Date = RadioflowApplication.debugDate
        if (RadioflowApplication.debugDate == null) {
            now = Date() //new java.util.Date(115, 05, 20, 17, 46, 0);
        }
        RadioflowApplication.debugDate = null
        Log.v("RadioflowService", "Opening database")
        val rdh = RadioflowDatabaseHelper(this@RadioflowService)
        val db: SQLiteDatabase = rdh.getWritableDatabase()
        Log.v("RadioflowService", "Database opened successful")
        Log.v("RadioflowService", "Querying podcast table")
        val c: Cursor = db.query("podcast", null, null, null, null, null, null)
        Log.v("RadioflowService", "Query successful")
        try {
            Log.v("RadioflowService", "Iterating through rows")
            val count: Int = c.getCount()
            Log.v("RadioflowService", "Row count $count")
            if (count > 0) while (c.moveToNext()) {
                Log.v("RadioflowService", "Iterating row")
                val id: Long = c.getLong(c.getColumnIndex("_id"))
                val title: String = c.getString(c.getColumnIndex("title"))
                mLastEpisodeURL = c.getString(c.getColumnIndex("last_episode_url"))
                Log.v(
                    "RadioflowService",
                    String.format("Latest episode url was %s", mLastEpisodeURL)
                )
                val feed_url: String = c.getString(c.getColumnIndex("feed_url"))
                Log.v("RadioflowService", "Feed URL is $feed_url")
                var url: URL? = null
                try {
                    url = URL(feed_url)
                } catch (e: MalformedURLException) {
                    e.printStackTrace()
                }
                if (url == null) continue
                var feed: RssFeed? = null
                try {
                    Log.v("RadioflowService", "Reading feed with $feed_url")
                    feed = RssReader.read(url)
                    Log.v("RadioflowService", "Read feed $feed_url successful")
                    val rssItems: ArrayList<RssItem> = feed.getRssItems()
                    Log.v("RadioflowService", "Iterating through feed items in $feed_url")
                    for (rssItem in rssItems) {
                        val pubDate: Date = rssItem.getPubDate()
                        val cal: Calendar = Calendar.getInstance()
                        cal.setTime(pubDate)
                        cal.add(Calendar.HOUR, 1)
                        val endDate: Date = cal.getTime()
                        Log.v("RadioflowService", "Checking feed date " + pubDate.toGMTString())
                        Log.v("RadioflowService", "Now is " + now.toGMTString())
                        if (now.after(pubDate) && now.before(endDate)) {
                            if (mLastEpisodeURL == null || mLastEpisodeURL != rssItem.getEnclosureURL()) {
                                mLastEpisodeURL = rssItem.getEnclosureURL()
                                Log.v(
                                    "RadioflowService",
                                    "Found new episode! " + pubDate.toGMTString()
                                )
                                // Add episode
                                val track: javax.sound.midi.Track =
                                    javax.sound.midi.Track(RadioflowApplication.SpokenService)
                                track.setIdentifier(rssItem.getEnclosureURL())
                                track.setUri(rssItem.getEnclosureURL())
                                track.setIsAvailable(true)
                                track.setName(rssItem.getTitle())
                                val album = Album(RadioflowApplication.SpokenService)
                                album.setIdentifier("none")
                                album.setName(feed.getTitle())
                                album.setIdentifier(url.toString())
                                track.setAlbum(album)
                                val cv = ContentValues()
                                cv.put("last_episode_url", mLastEpisodeURL)
                                try {
                                    Log.v("RadioflowService", "Updating podcast")
                                    val t = db.update(
                                        "podcast", cv,
                                        "_id='$id'", null
                                    )
                                    if (t < 1) {
                                        throw Exception("Error")
                                    }
                                    Log.v(
                                        "RadioflowService",
                                        String.format("%s rows updated with %s", t, mLastEpisodeURL)
                                    )
                                } catch (e: Exception) {
                                    Log.e(
                                        "RadioflowService",
                                        String.format("Podcast update failed %s", e.message)
                                    )
                                    Log.e("RadioflowService", "Podcast update failed")
                                }

                                // Merge this track into the queue
                                if (mPlayContext != null) {
                                    Log.v(
                                        "RadioflowService",
                                        "Enqueueing episode " + track.getName()
                                    )
                                    mPlayContext.enqueueTrack(track)
                                    Log.v(
                                        "RadioflowService",
                                        "Enqueued episode " + track.getName()
                                            .toString() + " successful"
                                    )
                                }
                                break // TODO remove this later
                            }
                        }
                    }
                } catch (e: SAXException) {
                    e.printStackTrace()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        db.close()
    }

    fun startRadioflow() {
        radioflowExecutor.scheduleAtFixedRate(mMashcastTask, 10, 60, TimeUnit.SECONDS)
    }

    fun stopRadioflow() {
        radioflowExecutor.shutdown()
    }

    var mClient: Messenger? = null
    fun startService(service: Intent?): ComponentName {
        return super.startService(service)
    }

    private val mAudioFocusChangeListener = OnAudioFocusChangeListener { }
    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {}
    fun skipToNext() {
        if (mPlayContext != null) {
            mPlayContext.stop()
            mPlayContext.playNext()
        }
    }

    fun seek(pos: Long) {
        if (mPlayContext != null) mPlayContext.getCurrentTrack().seek(pos)
    }

    fun refreshPodcasts() {
        if (radioflowExecutor != null) radioflowExecutor.schedule(
            mMashcastTask,
            0,
            TimeUnit.SECONDS
        )
    }

    fun playPause() {
        if (mPlayContext != null) {
            if (mPlayContext.getCurrentTrack() != null) {
                if (mPlayContext.getCurrentTrack().isPaused()) {
                    mPlayContext.getCurrentTrack().resume()
                } else {
                    mPlayContext.getCurrentTrack().pause()
                }
            }
        }
    }

    fun playPlaylist(uri: String?) {
        val result = mAudioManager!!.requestAudioFocus(
            mAudioFocusChangeListener,  // Use the music stream.
            AudioManager.STREAM_MUSIC,  // Request permanent focus.
            AudioManager.AUDIOFOCUS_GAIN
        )
        if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            // Start playback.
            if (uri == null) {
                return
            }
            val parts = uri.split(":").toTypedArray()
            val user = parts[2]
            val identifier = parts[4]
            Log.v("RadioflowService", "$user $identifier")
            musicService.getPlaylist(uri, object : PlaylistLoadedCallback() {
                fun onPlaylistLoaded(playlist: TrackList?) {
                    if (mPlayContext == null) {
                        return
                    }
                    musicService.getPlaylistTracks(0, playlist, object : TrackListLoadedCallback() {
                        fun onTrackListLoaded(tracks: List<javax.sound.midi.Track?>?) {
                            if (mPlayContext == null) {
                                return
                            }
                            if (mPlayContext.getCurrentTrack() != null) {
                                mPlayContext.getCurrentTrack().pause()
                            }
                            mPlayContext.clear()
                            mPlayContext.setTracklist(playlist)
                            mPlayContext.addTracks(tracks)
                            mPlayContext.playNext()
                            val i = Intent("se.radioflow.radioflow.TRACK_CHANGED")
                            i.putExtra("track", mPlayContext.getCurrentTrack())
                            i.putExtra("playlist", playlist)
                            sendBroadcast(i)
                        }

                        fun onError() {}
                    })
                }

                fun onError() {}
            })
        }
    }

    fun playPlaylist(playlist: TrackList, position: Int) {
        val result = mAudioManager!!.requestAudioFocus(
            mAudioFocusChangeListener,  // Use the music stream.
            AudioManager.STREAM_MUSIC,  // Request permanent focus.
            AudioManager.AUDIOFOCUS_GAIN
        )
        if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            // Start playback.
            playlist.getService()
                .getPlaylistTracks(0, playlist, object : TrackListLoadedCallback() {
                    fun onTrackListLoaded(tracks: List<javax.sound.midi.Track?>?) {
                        if (mPlayContext == null) {
                            return
                        }
                        Log.v("Radioflow", "Staring playing playlist tracks")
                        if (mPlayContext.getCurrentTrack() != null) {
                            mPlayContext.getCurrentTrack().pause()
                        }
                        mPlayContext.setTracklist(playlist)
                        mPlayContext.clear()
                        mPlayContext.addTracks(tracks)
                        mPlayContext.skipTracks(position)
                        mPlayContext.playNext()
                        val i = Intent("se.radioflow.radioflow.TRACK_CHANGED")
                        i.putExtra("track", mPlayContext.getCurrentTrack())
                        i.putExtra("playlist", playlist)
                        sendBroadcast(i)
                    }

                    fun onError() {}
                })
        }
    }

    fun playPlaylist(playlist: TrackList) {
        playPlaylist(playlist, 0)
    }

    val mBinder: IBinder = RadioflowBinder()
    val isPlaying: Boolean
        get() {
            if (mPlayContext != null) if (mPlayContext.getCurrentTrack() != null) {
                return !mPlayContext.getCurrentTrack().isPaused()
            }
            return false
        }

    inner class RadioflowBinder : Binder() {
        val service: RadioflowService
            get() = this@RadioflowService
    }

    fun onBind(intent: Intent?): IBinder {
        return mBinder
    }

    companion object {
        // TODO: Replace with your client ID
        private const val CLIENT_ID = "0ae79f4d231440e69c87b529d753b12c"
        const val MSG_PLAYBACK_STARTED = 0x30
        private const val MSG_PLAYBACK_ENDED = 0x50
        private const val MSG_MUSIC_SERVICE_INITIALIZED = 0x6
        private const val MSG_GOT_PLAYLIST = 0x60
        const val MSG_SEEK_TO_NEAR_END = 0x2009
        const val MSG_REGISTER_CLIENT = 13123
        private const val MSG_TRACK_CHANGED = 1251
        private const val MSG_TRACK_STATE_CHANGED = 523532
        const val PAUSED = 0
        const val PLAYING = 1
        const val STOPPED = -1

        // TODO: Replace with your redirect URI
        private var mPlayContext: PlayContext? = null
        private const val REDIRECT_URI = "radioflow://callback"
        const val MSG_PLAY_TRACK = 0x01
        const val MSG_GET_PLAYLIST = 0x38
        const val MSG_PLAY_PLAYLIST = 0x28
        const val MSG_PAUSE_PLAYBACK = 0x68
        const val MSG_START_RADIOFLOW = 0x88
        const val MSG_STOP_RADIOFLOW = 0x1248
        const val MSG_RESUME_PLAYBACK = 0x48
        const val MSG_REGISTER_CLENT = 0x77
        const val MSG_LOGGED_IN = 0x97
        const val MSG_REFRESH_PODCASTS = 0x297
        const val MSG_SKIP_TO_NEXT = 0x497
        const val MSG_PLAYBACK_PAUSED = 0x1497
        const val MSG_PLAYBACK_RESUMED = 0x8497
        const val MSG_PLAYPAUSE = 0x9923
        const val MSG_SEEK = 0x2497
        var isRunning = false
        var mImages: Hashtable<String, Drawable> = Hashtable()

        /**
         * @from http://stackoverflow.com/questions/3791448/creating-a-thread-to-asynchronously-download-xml-for-usage-in-ui-elements
         * @param _url
         * @return
         */
        fun downloadImage(_url: String?): Drawable? {
            //Prepare to download image
            val url: URL
            var out: BufferedOutputStream
            val `in`: InputStream
            val buf: BufferedInputStream?

            //BufferedInputStream buf;
            try {
                url = URL(_url)
                `in` = url.openStream()

                /*
             * THIS IS NOT NEEDED
             *
             * YOU TRY TO CREATE AN ACTUAL IMAGE HERE, BY WRITING
             * TO A NEW FILE
             * YOU ONLY NEED TO READ THE INPUTSTREAM
             * AND CONVERT THAT TO A BITMAP
            out = new BufferedOutputStream(new FileOutputStream("testImage.jpg"));
            int i;

             while ((i = in.read()) != -1) {
                 out.write(i);
             }
             out.close();
             in.close();
             */

                // Read the inputstream
                buf = BufferedInputStream(`in`)

                // Convert the BufferedInputStream to a Bitmap
                val bMap = BitmapFactory.decodeStream(buf)
                if (`in` != null) {
                    `in`.close()
                }
                if (buf != null) {
                    buf.close()
                }
                return BitmapDrawable(bMap)
            } catch (e: Exception) {
                Log.e("Error reading file", e.toString())
            }
            return null
        }

        fun assignImage(url: String?, destinationView: ImageView) {
            downloadImage(url, object : ImageDownloadedHandler {
                override fun onImageDownloaded(image: Drawable?) {
                    destinationView.setImageDrawable(image)
                }
            })
        }

        val playContext: PlayContext?
            get() = mPlayContext

        fun downloadImage(url: String?, downloadHandler: ImageDownloadedHandler) {
            // Get from the cache if available
            if (mImages.containsKey(url)) {
                downloadHandler.onImageDownloaded(mImages.get(url))
                return
            }

            // Otherewise download
            val downloader = object : AsyncTask<String?, String?, Drawable?>() {
                protected override fun doInBackground(vararg params: String): Drawable? {
                    return downloadImage(params[0])
                }

                override fun onPostExecute(image: Drawable?) {
                    downloadHandler.onImageDownloaded(image)
                }
            }.execute(url)
        }

        var mCurrentPlaylist: Playlist? = null
        val currentPlaylistStatic: Playlist?
            get() = mCurrentPlaylist
        var mCurrentTrack: javax.sound.midi.Track? = null
        val currentStaticTrack: javax.sound.midi.Track?
            get() = mCurrentTrack
    }
}