package se.stadius.app.models

import org.json.JSONException

import org.json.JSONObject

import se.stadius.app.service.MusicService


data class Category(val service: MusicService?, val obj: JSONObject?) :
    Resource(service!!, obj!!)
