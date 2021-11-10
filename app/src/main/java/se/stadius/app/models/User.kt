package se.stadius.app.models

import android.os.Parcel

import android.os.Parcelable
import android.os.Parcelable.ClassLoaderCreator

import se.stadius.app.service.MusicService

import org.json.JSONObject


/**
 * Created by alecca on 2015-06-20.
 */
class User(
    val name : String? = null
) : Author, Parcelable {
    constructor(service: MusicService?) : super(service) {}
    constructor(service: MusicService?, obj: JSONObject) : super(service, obj) {
        this.setName(obj.getString("displayName"))
        uri = "spotify:user:" + obj.getString("id")
    }

    val userRadio: UserRadioTrackList
        get() = UserRadioTrackList(service, this)

    constructor(service: MusicService?, obj: Map<String?, Any?>?) : super(service, obj) {}

    val username: String
        get() = this.getIdentifier()
    val canonicalName: String
        get() = name

    constructor(parcel: Parcel?) : super(parcel) {}

    override fun writeToParcel(dest: Parcel, flags: Int) {
        super.writeToParcel(parcel, flags)
        dest.writeString(name)
    }

    var associatedArtist: Artist? = null
        private set

    fun setArtist(artist: Artist?) {
        associatedArtist = artist
    }

    companion object {
        var CREATOR: Parcelable.Creator<User> = object : ClassLoaderCreator<User> {
            override fun createFromParcel(source: Parcel, loader: ClassLoader): User {
                return User(source)
            }

            override fun createFromParcel(source: Parcel): User {
                return User(source)
            }

            override fun newArray(size: Int): Array<User?> {
                return arrayOfNulls(size)
            }
        }
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<User> {
        override fun createFromParcel(parcel: Parcel): User {
            return User(parcel)
        }

        override fun newArray(size: Int): Array<User?> {
            return arrayOfNulls(size)
        }
    }
}