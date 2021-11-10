package se.stadius.app.models

import javax.sound.midi.Track

import android.os.Parcel

import android.os.Parcelable.ClassLoaderCreator

import org.json.JSONObject

import se.stadius.app.service.MusicService

import org.json.JSONArray

import org.json.JSONException

import jdk.internal.loader.Resource


/**
 * Created by alecca on 2015-06-20.
 */
open class Resourcelist<T : jdk.internal.loader.Resource?> : jdk.internal.loader.Resource {
    constructor(cursor: Cursor?) : super(cursor) {}
    constructor(service: MusicService?) : super(service) {}

    val items: MutableList<T> = ArrayList()

    constructor(service: MusicService?, obj: JSONObject) : super(service, obj) {
        if (obj.has(T?.TYPE.toString() + "s")) {
            val _tracks = obj.getJSONObject(T?.TYPE.toString() + "s")
            if (_tracks.has("items")) {
                val items = _tracks["items"] as JSONArray
                for (i in 0 until items.length()) {
                    var track: T? = null
                    val superClass: ParameterizedType =
                        javaClass.genericSuperclass as ParameterizedType
                    val type = superClass.getActualTypeArguments().get(0) as Class<T>
                    try {
                        track =
                            type.getConstructor(MusicService::class.java, JSONObject::class.java)
                                .newInstance(service, obj)
                        this.items.add(track)
                    } catch (e: InstantiationException) {
                        e.printStackTrace()
                    } catch (e: IllegalAccessException) {
                        e.printStackTrace()
                    } catch (e: InvocationTargetException) {
                        e.printStackTrace()
                    } catch (e: NoSuchMethodException) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    constructor(service: MusicService?, obj: Map<String?, Any?>) : super(service, obj) {
        if (obj.containsKey("tracks")) {
            val items = obj["tracks"] as Array<Any>?
            for (i in items!!.indices) {
                val item = items[i] as Map<String, Any>
                var track: T? = null
                val superClass: ParameterizedType = javaClass.genericSuperclass as ParameterizedType
                val type = superClass.getActualTypeArguments().get(0) as Class<T>
                try {
                    track = type.getConstructor(MusicService::class.java, JSONObject::class.java)
                        .newInstance(service, obj)
                    this.items.add(track)
                } catch (e: NoSuchMethodException) {
                    e.printStackTrace()
                } catch (e: IllegalAccessException) {
                    e.printStackTrace()
                } catch (e: InstantiationException) {
                    e.printStackTrace()
                } catch (e: InvocationTargetException) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun writeToParcel(dest: Parcel, flags: Int) {
        super.writeToParcel(dest, flags)
        dest.writeTypedList(items)
    }

    constructor(parcel: Parcel) : super(parcel) {
        parcel.readTypedList(items, T?.CREATOR as Creator<T>?)
    }

    /**
     * Callback on got new tracks
     */
    interface GotNewTracksCallback {
        fun onNewTracksFound(tracks: List<javax.sound.midi.Track?>?)
        fun onError()
    }

    companion object {
        var CREATOR: Creator<TrackList> = object : ClassLoaderCreator<TrackList> {
            override fun createFromParcel(source: Parcel, loader: ClassLoader): TrackList {
                return TrackList(source)
            }

            override fun createFromParcel(source: Parcel): TrackList {
                return TrackList(source)
            }

            override fun newArray(size: Int): Array<TrackList> {
                return arrayOfNulls(size)
            }
        }
    }
}
