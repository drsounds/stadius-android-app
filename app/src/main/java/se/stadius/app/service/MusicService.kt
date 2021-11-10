package se.stadius.app.service

import jdk.internal.loader.Resource

import javax.sound.midi.Track

import android.os.Parcel

import android.os.Parcelable


/**
 * Created by alecca on 2015-06-20.
 */
abstract class MusicService : Parcelable {
    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {}

    constructor() {}

    var radioflowService: RadioflowService? = null

    constructor(parcel: Parcel?) {}

    private val mService: RadioflowService? = null

    constructor(service: RadioflowService?) {}

    var playbackEventListener: PlaybackEventListener? = null
    val context: Context?
        get() = radioflowService

    interface PlaybackEventListener {
        fun onPlaybackStarted(track: javax.sound.midi.Track?)
        fun onPlaybackEnded(track: javax.sound.midi.Track?)
        fun onPlaybackPaused(track: javax.sound.midi.Track?)
        fun onPositionChanged(track: javax.sound.midi.Track?, position: Long, duration: Long)
        fun musicServiceInitialized()
    }

    interface UserLoadedCallback {
        fun onUserLoaded(user: User?)
        fun onError()
    }

    interface TrackListLoadedCallback {
        fun onTrackListLoaded(tracks: List<javax.sound.midi.Track?>?)
        fun onError()
    }

    interface PlaylistListLoadedCallback {
        fun onPlaylistListLoaded(trackCollection: List<Playlist?>?)
        fun onError()
    }

    interface UserListLoadedCallback {
        fun onUsersLoaded(users: List<User?>?)
    }

    interface PlaylistLoadedCallback {
        fun onPlaylistLoaded(trackCollection: TrackList?)
        fun onError()
    }

    interface TrackLoadedCallback {
        fun onTrackLoaded(track: javax.sound.midi.Track?)
        fun onError()
    }

    interface IsFollowingCallback {
        fun onResult(isFollowing: Boolean)
        fun onError()
    }

    abstract fun fetchNewTracks(
        tracklist: TrackList?,
        iteration: Int,
        callback: TrackListLoadedCallback?
    )

    abstract val isLoggedIn: Boolean
    abstract val id: String?

    abstract fun play(track: javax.sound.midi.Track?)
    abstract fun pause()
    abstract fun resume()
    abstract fun isFollowingResource(
        t: jdk.internal.loader.Resource?,
        callback: IsFollowingCallback?
    )

    abstract fun toggleFollowResource(resource: jdk.internal.loader.Resource?)
    abstract fun stop()
    abstract val position: Long
    abstract val duration: Long
    abstract val isPaused: Boolean

    abstract fun seek(position: Long)
    abstract fun getFriends(page: Int, callback: UserListLoadedCallback?)
    abstract fun getUser(uri: String?, callback: UserLoadedCallback?)
    abstract fun getPlaylistsForUser(uri: String?, page: Int, callback: PlaylistListLoadedCallback?)
    abstract fun getPlaylist(uri: String?, callback: PlaylistLoadedCallback?)
    abstract fun getMyPlaylists(page: Int, callback: PlaylistListLoadedCallback?)
    abstract fun getPlaylistTracks(
        page: Int,
        playlist: TrackList?,
        callback: TrackListLoadedCallback?
    )

    abstract fun getTrackById(identifier: String?, callback: TrackLoadedCallback?)
    interface LoginEventHandler {
        fun loggedIn()
    }

    var loginEventHandler: LoginEventHandler? = null
}