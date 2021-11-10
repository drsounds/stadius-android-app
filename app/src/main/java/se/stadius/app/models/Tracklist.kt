package se.stadius.app.models

import javax.sound.midi.Track

import se.stadius.app.service.MusicService

import se.stadius.app.service.RadioflowService

import android.content.Intent

import android.content.ComponentName

import android.os.IBinder

import android.content.ServiceConnection
import android.database.Cursor

import android.os.Parcel

import org.json.JSONException

import org.json.JSONObject
import se.stadius.app.service.MusicService.TrackListLoadedCallback
import se.stadius.app.service.RadioflowService.RadioflowBinder


/**
 * Created by alecca on 2015-06-20.
 */
data class TrackList : Resourcelist<javax.sound.midi.Track?> {
    val tracks: List<Any>
        get() = getItems() as List<javax.sound.midi.Track>

    constructor(cursor: Cursor?) : super(cursor) {}
    constructor(service: MusicService?) : super(service) {}
    constructor(service: MusicService?, obj: JSONObject?) : super(service, obj) {}
    constructor(service: MusicService?, obj: Map<String?, Any?>?) : super(service, obj) {}
    constructor(parcel: Parcel?) : super(parcel) {}

    fun toPlayContext(service: RadioflowService?): PlayContext {
        return PlayContext(service, this)
    }

    fun play(context: Context) {
        if (RadioflowApplication.Service != null) {
            RadioflowApplication.Service.playPlaylist(this)
        } else {
            val conn: ServiceConnection = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName, service: IBinder) {
                    RadioflowApplication.Service = (service as RadioflowBinder).service
                    RadioflowApplication.Service.playPlaylist(this@TrackList)
                }

                override fun onServiceDisconnected(name: ComponentName) {}
            }
            val i = Intent(context, RadioflowService::class.java)
            context.startService(i)
            context.bindService(i, conn, Context.BIND_AUTO_CREATE)
        }
    }

    fun play(context: Context, position: Int) {
        if (RadioflowApplication.Service != null) {
            RadioflowApplication.Service.playPlaylist(this, position)
        } else {
            val conn: ServiceConnection = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName, service: IBinder) {
                    RadioflowApplication.Service = (service as RadioflowBinder).service
                    RadioflowApplication.Service.playPlaylist(this@TrackList, position)
                }

                override fun onServiceDisconnected(name: ComponentName) {}
            }
            val i = Intent(context, RadioflowService::class.java)
            context.startService(i)
            context.bindService(i, conn, Context.BIND_AUTO_CREATE)
        }
    }

    fun requestNewTracks(page: Int, callback: GotNewTracksCallback) {
        getService().fetchNewTracks(this, page, object : TrackListLoadedCallback {
            override fun onTrackListLoaded(tracks: List<javax.sound.midi.Track?>?) {
                callback.onNewTracksFound(tracks)
            }

            override fun onError() {
                callback.onError()
            }
        })
    }
}