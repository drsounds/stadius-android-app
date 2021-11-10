package se.stadius.app.models

import org.json.JSONException

import org.json.JSONObject

import se.stadius.app.service.MusicService

import android.os.Parcel


/**
 * Created by alecca on 16-08-04.
 */
data class Artist(
    user : User? = null
) : Author {
    constructor(parcel: Parcel?) : super(parcel) {}
    constructor(service: MusicService?, obj: Map<String?, Any?>?) : super(service, obj) {}
    constructor(service: MusicService?) : super(service) {}
    constructor(service: MusicService?, obj: JSONObject?) : super(service, obj) {}

}