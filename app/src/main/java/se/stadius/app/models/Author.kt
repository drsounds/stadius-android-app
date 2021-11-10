package se.stadius.app.models

import org.json.JSONException

import org.json.JSONObject

import se.stadius.app.service.MusicService

import android.os.Parcel
import android.os.Parcelable
import android.os.Parcelable.ClassLoaderCreator


data class Author(
    val name: String?
) : Resource(name) {
    constructor(parcel: Parcel?) : super(parcel) {}
    constructor(service: MusicService?, obj: Map<String?, Any?>?) : super(
        service,
        obj!!
    ) {
    }

    constructor(service: MusicService?) : super(service) {}

    override fun writeToParcel(dest: Parcel, flags: Int) {
        super.writeToParcel(dest, flags)
    }

    constructor(service: MusicService?, obj: JSONObject?) : super(service!!, obj!!) {}

    companion object {
        val CREATOR: Parcelable.Creator<Author> = object : ClassLoaderCreator<Author> {
            override fun createFromParcel(source: Parcel, loader: ClassLoader): Author {
                return Author(source)
            }

            override fun createFromParcel(source: Parcel): Author {
                return Author(source)
            }

            override fun newArray(size: Int): Array<Author> {
                return arrayOfNulls(size)
            }
        }
    }
}