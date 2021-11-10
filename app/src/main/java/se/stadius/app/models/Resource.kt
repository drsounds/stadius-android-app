package se.stadius.app.models

import se.stadius.app.service.MusicService

import android.os.Parcel

import org.json.JSONArray

import org.json.JSONException

import org.json.JSONObject

import android.os.Parcelable.ClassLoaderCreator

import android.os.Parcelable
import se.stadius.app.service.MusicService.IsFollowingCallback


/**
 * Created by alecca on 2015-06-20.
 */
data class Resource(
    val name : String? = null,
    val identifier: String? = null
) : Parcelable {
    var identifier: String? = null
    var uri: String? = null
    private val mAuthors: List<Author> = ArrayList<Author>()
    val authors: List<Any>
        get() = mAuthors
    var collection: TrackList? = null
    var list: TrackList? = null
    var imageUrl: String? = null
    var description: String? = null

    override fun equals(o: Any?): Boolean {
        if (o == null) return false
        if (o is Resource) {
            val playlist = o
            return if (playlist.uri != null && uri != null) playlist.uri == uri else false
        }
        return super.equals(o)
    }

    fun toggleFollow() {
        service!!.toggleFollowResource(this)
    }

    fun play() {}
    fun play(context: Context?) {}
    var service: MusicService? = null
        private set

    constructor(cursor: Cursor) {
        identifier = cursor.getString(cursor.getColumnIndex("id"))
    }

    constructor(service: MusicService?, obj: Map<String?, Any?>) {
        identifier = obj["identifier"] as String?
        name = obj["name"] as String?
        this.service = service
    }

    constructor(service: MusicService?) {
        this.service = service
    }

    constructor(parcel: Parcel) {
        identifier = parcel.readString()
        name = parcel.readString()
        description = parcel.readString()
        imageUrl = parcel.readString()
        collection = parcel.readParcelable(TrackList::class.java.classLoader)
        parcel.readTypedList(mAuthors, Author.CREATOR)
    }

    constructor(service: MusicService, obj: JSONObject) {
        if (obj.has("image")) {
            imageUrl = obj.getString("image")
        }
        if (obj.has("images")) {
            val _images = obj.getJSONArray("images")
            imageUrl = _images.getJSONObject(0).getString("url")
        }
        if (obj.has("name")) name = obj.getString("name")
        if (obj.has("id")) identifier = obj.getString("id")
        if (obj.has("identifier")) identifier = obj.getString("identifier")
        if (obj.has("uri")) {
            uri = obj.getString("uri")
        } else {
            uri = service.id + ":user:" + identifier
        }
        this.service = service
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(identifier)
        dest.writeString(name)
        dest.writeString(description)
        dest.writeString(imageUrl)
        dest.writeParcelable(collection, 0)
        dest.writeTypedList(authors)
    }

    fun isFollowing(callback: IsFollowingCallback) {
        if (service == null) callback.onError()
        service!!.isFollowingResource(this, callback)
    }

    override fun hashCode(): Int {
        var result = name?.hashCode() ?: 0
        result = 31 * result + (identifier?.hashCode() ?: 0)
        result = 31 * result + (uri?.hashCode() ?: 0)
        result = 31 * result + mAuthors.hashCode()
        result = 31 * result + (collection?.hashCode() ?: 0)
        result = 31 * result + (list?.hashCode() ?: 0)
        result = 31 * result + (imageUrl?.hashCode() ?: 0)
        result = 31 * result + (description?.hashCode() ?: 0)
        result = 31 * result + (service?.hashCode() ?: 0)
        return result
    }

    companion object {
        var TYPE = "resource"
        var CREATOR: Parcelable.Creator<Resource> = object : ClassLoaderCreator<Resource> {
            override fun createFromParcel(source: Parcel, loader: ClassLoader): Resource {
                return Resource(source)
            }

            override fun createFromParcel(source: Parcel): Resource {
                return Resource(source)
            }

            override fun newArray(size: Int): Array<Resource> {
                return arrayOfNulls(size)
            }
        }
    }
}
