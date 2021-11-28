package se.stadius.app.service

import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request
import se.stadius.app.models.*

class DiscoverService {
     fun getDiscover(cat : String, lang : String) : Discover? {
        val client = OkHttpClient.Builder().build()
        val request = Request.Builder()
            .url("https://api.nplay.se/discover.json?cat=$cat&lang=$lang")
            .build()

        val result = client.newCall(request).execute()
        if (result.code == 200) {
            val gson = Gson()
            val body = result.body!!.string()
            return gson.fromJson(body, Discover::class.java)
        }
        return null
    }
}