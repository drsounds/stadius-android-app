package se.stadius.app.service

import android.content.Context
import se.stadius.app.models.Episode

import javax.sound.midi.Track

import android.os.AsyncTask

import android.content.Intent

import jdk.internal.loader.Resource

import android.media.MediaPlayer
import android.media.MediaPlayer.OnCompletionListener
import android.media.MediaPlayer.OnPreparedListener

import org.json.JSONException

import org.json.JSONArray

import org.json.JSONObject

import android.os.Parcel

import android.os.Parcelable
import android.util.Log
import se.stadius.app.models.Resource
import se.stadius.app.models.Show
import se.stadius.app.models.TrackList
import se.stadius.app.service.MusicService.*
import java.io.*
import java.lang.Exception
import java.lang.StringBuilder
import java.net.URL
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap


/**
 * Created by alecca on 2015-06-20.
 */
class PodcastMusicService : MusicService, Parcelable {
    constructor(service: RadioflowService?) : super(service) {}

    override fun fetchNewTracks(
        tracklist: TrackList?,
        iteration: Int,
        callback: TrackListLoadedCallback?
    ) {
    }

    private val mContext: Context? = null
    override val isLoggedIn: Boolean
        get() = true

    constructor() : super() {}
    constructor(parcel: Parcel?) : super(parcel) {

    }

    interface FeaturedPodcastsHandler<T :  Resource?> {
        fun onReceivedFeaturedPodcasts(podcasts: List<T>?)
        fun onError()
    }

    private fun loadAssetTextAsString(context: Context, name: String): String? {
        var `in`: BufferedReader? = null
        try {
            val buf = StringBuilder()
            val `is`: InputStream = context.getAssets().open(name)
            `in` = BufferedReader(InputStreamReader(`is`))
            var str: String?
            var isFirst = true
            while (`in`.readLine().also { str = it } != null) {
                if (isFirst) isFirst = false else buf.append('\n')
                buf.append(str)
            }
            return buf.toString()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            if (`in` != null) {
                try {
                    `in`.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
        return null
    }

    inner class JSONDownloadAsyncTask :
        AsyncTask<String?, String?, JSONObject?>() {
        override fun doInBackground(params: Array<String?>): JSONObject? {
            val url = params[0]
            val str = downloadString(params.get(0)) ?: return null
            try {
                return JSONObject(str)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            return null
        }
    }

    @Throws(JSONException::class)
    private fun jsonArrayToPodcasts(data: JSONArray): List<Show> {
        val podcasts: MutableList<Show> = ArrayList()
        for (i in 0 until data.length()) {
            podcasts.add(Show(this, data.getJSONObject(i)))
        }
        return podcasts
    }

    @Throws(JSONException::class)
    private fun jsonArrayToCategories(data: JSONArray): List<Category> {
        val categories: MutableList<Category> = ArrayList()
        for (i in 0 until data.length()) {
            categories.add(Category(this, data.getJSONObject(i)))
        }
        return categories
    }

    fun getPodcasts(
        category: String?,
        page: Int,
        limit: Int,
        handler: FeaturedPodcastsHandler<Podcast>
    ) {
        var url: String =
            BASE_URL + "/podcast/?format=json&p=" + page.toString() + "&limit=" + limit.toString()
        if (category != null) {
            url += "&category=$category"
        }
        object : JSONDownloadAsyncTask() {
            protected override fun onPostExecute(jsonObject: JSONObject) {
                if (jsonObject != null) {
                    try {
                        val objects = jsonObject.getJSONArray("objects")
                        handler.onReceivedFeaturedPodcasts(jsonArrayToPodcasts(objects))
                        return
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
                handler.onError()
            }
        }.execute(url)
    }

    fun getCategories(
        category: String?,
        page: Int,
        limit: Int,
        handler: FeaturedPodcastsHandler<Category>
    ) {
        var url: String =
            BASE_URL + "/category/?format=json&p=" + page.toString() + "&limit=" + limit.toString()
        if (category != null) {
            url += "&category=$category"
        }
        object : JSONDownloadAsyncTask() {
            protected override fun onPostExecute(jsonObject: JSONObject) {
                if (jsonObject != null) {
                    try {
                        val objects = jsonObject.getJSONArray("objects")
                        handler.onReceivedFeaturedPodcasts(jsonArrayToCategories(objects))
                        return
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
                handler.onError()
            }
        }.execute(url)
    }

    override val id: String
        get() = "podcast"
    private var mCurrentTrack: javax.sound.midi.Track? = null
    private var mMediaPlayer: MediaPlayer? = null
    override fun play(track: javax.sound.midi.Track) {
        mCurrentTrack = track
        mMediaPlayer = MediaPlayer.create(context, Uri.parse(track.getUri()))
        mMediaPlayer!!.start()
        mMediaPlayer!!.setOnCompletionListener {
            if (playbackEventListener != null) {
                playbackEventListener!!.onPlaybackEnded(mCurrentTrack)
            }
        }
        mMediaPlayer!!.setOnPreparedListener {
            playbackEventListener!!.onPlaybackStarted(
                mCurrentTrack
            )
        }
        if (mTimer != null) {
            mTimer.cancel()
            mTimer = null
        }
        mTimer = Timer()
        /*mTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                getPlaybackEventListener().onPositionChanged(mCurrentTrack,  mMediaPlayer.getCurrentPosition(), mMediaPlayer.getDuration());
            }
        }, 0, 100);*/
    }

    override fun pause() {
        if (mMediaPlayer != null) {
            mMediaPlayer!!.pause()
            Log.v("Radioflow", "Track stopped")
            isPaused = true
        }
    }

    override fun resume() {
        if (mMediaPlayer != null) {
            mMediaPlayer!!.start()
            isPaused = false
        }
    }

    override fun stop() {
        if (mMediaPlayer != null) {
            mMediaPlayer!!.stop()
            isPaused = false
            if (mTimer != null) mTimer.cancel()
        }
    }

    override var isPaused = false
        private set
    override val position: Long
        get() = if (mMediaPlayer != null) {
            mMediaPlayer!!.currentPosition.toLong()
        } else -1
    override val duration: Long
        get() {
            return if (mMediaPlayer != null) {
                mMediaPlayer!!.duration.toLong()
            } else -1
        }

    fun isFollowingResource(t: jdk.internal.loader.Resource, callback: IsFollowingCallback) {
        if (RadioflowApplication.getAppContext() == null) {
            callback.onError()
        }
        val dbh = RadioflowDatabaseHelper(RadioflowApplication.getAppContext())
        callback.onResult(dbh.isFollowingPodcast(t.getUri(), RadioflowApplication.getAppContext()))
    }

    override fun toggleFollowResource(resource: jdk.internal.loader.Resource) {
        val dbh = RadioflowDatabaseHelper(context)
        if (resource is Podcast) {
            val podcast: Podcast = resource as Podcast
            if (dbh.isFollowingPodcast(podcast.getUri(), context)) {
                dbh.unfollowPodcast(podcast.getUri())
            } else {
                dbh.followPodcast(podcast.getName(), podcast.getUri())
            }
            if (dbh.isFollowingPodcast(podcast.getUri(), context)) {
                val intent = Intent("se.radioflow.radioflow.FOLLOW_CHANGED")
                intent.putExtra("resource", podcast)
                context.sendBroadcast(intent)
                intent.putExtra("following", true)
            } else {
                val intent = Intent("se.radioflow.radioflow.FOLLOW_CHANGED")
                context.sendBroadcast(intent)
                intent.putExtra("resource", podcast)
                intent.putExtra("following", false)
            }
        }
    }

    override fun seek(position: Long) {
        if (mMediaPlayer != null) {
            mMediaPlayer!!.seekTo(position.toInt())
        }
    }

    override fun getFriends(page: Int, callback: UserListLoadedCallback?) {}
    override fun getUser(uri: String?, callback: UserLoadedCallback?) {}
    override fun getPlaylistsForUser(
        uri: String?,
        page: Int,
        callback: PlaylistListLoadedCallback?
    ) {
    }

    override fun getPlaylist(uri: String?, callback: PlaylistLoadedCallback?) {
        loadRssFeed(uri, object : RssLoadedCallback {
            override fun onRssFeedLoaded(rssFeed: RssFeed?) {
                val tracks: List<javax.sound.midi.Track> = ArrayList<javax.sound.midi.Track>()
                if (rssFeed == null) {
                    callback!!.onError()
                }
                val podcast = Podcast(this@PodcastMusicService, rssFeed)
                callback!!.onPlaylistLoaded(podcast)
            }

            override fun onError() {
                callback!!.onError()
            }
        })
    }

    override fun getMyPlaylists(page: Int, callback: PlaylistListLoadedCallback?) {}
    var mRssFeeds: HashMap<String?, RssFeed?> = HashMap()

    interface RssLoadedCallback {
        fun onRssFeedLoaded(feed: RssFeed?)
        fun onError()
    }

    fun loadRssFeed(uri: String?, callback: RssLoadedCallback) {
        if (mRssFeeds.containsKey("uri")) {
            callback.onRssFeedLoaded(mRssFeeds["uri"])
            return
        }
        val loader: AsyncTask<String?, String, RssFeed> =
            object : AsyncTask<String?, String?, RssFeed?>() {
                override fun onPostExecute(rssFeed: RssFeed?) {
                    if (rssFeed == null) {
                        callback.onError()
                    }
                    mRssFeeds[uri] = rssFeed
                    callback.onRssFeedLoaded(rssFeed)
                }

                protected override fun doInBackground(vararg params: String): RssFeed? {
                    try {
                        val url = URL(params[0])
                        return RssReader.read(url)
                    } catch (e: SAXException) {
                        e.printStackTrace()
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                    return null
                }
            }
        loader.execute(uri)
    }

    fun getPlaylistTracks(page: Int, playlist: TrackList, callback: TrackListLoadedCallback) {
        if (playlist is Podcast) {
            val podcast: Podcast = playlist as Podcast
            loadRssFeed(playlist.getUri(), object : RssLoadedCallback {
                override fun onRssFeedLoaded(rssFeed: RssFeed?) {
                    val tracks: MutableList<javax.sound.midi.Track?> =
                        ArrayList<javax.sound.midi.Track?>()
                    if (rssFeed == null) {
                        callback.onError()
                    }
                    for (item in rssFeed.getRssItems()) {
                        val track: javax.sound.midi.Track =
                            Episode(this@PodcastMusicService, item, podcast)
                        tracks.add(track)
                    }
                    callback.onTrackListLoaded(tracks)
                }

                override fun onError() {}
            })
        }
    }

    override fun getTrackById(identifier: String?, callback: TrackLoadedCallback?) {
        return
    }

    companion object {
        private var mTimer: Timer? = null

        /**
         * @from http://stackoverflow.com/questions/3791448/creating-a-thread-to-asynchronously-download-xml-for-usage-in-ui-elements
         * @param _url
         * @return
         */
        fun downloadString(_url: String?): String? {
            //Prepare to download image
            val url: URL
            var out: BufferedOutputStream
            val `in`: InputStream
            var buf: BufferedInputStream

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
                var output: String = ""
                // Read the inputstream
                // Convert the BufferedInputStream to a Bitmap
                val scan = Scanner(`in`)
                val str = ""
                while (scan.hasNext()) {
                    output += scan.next()
                }
                return output
            } catch (e: Exception) {
                Log.e("Error reading file", e.toString())
            }
            return null
        }

        var BASE_URL = "http://api.radioflow.se/v1"
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        super.writeToParcel(parcel, flags)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<PodcastMusicService> {
        override fun createFromParcel(parcel: Parcel): PodcastMusicService {
            return PodcastMusicService(parcel)
        }

        override fun newArray(size: Int): Array<PodcastMusicService?> {
            return arrayOfNulls(size)
        }
    }
}