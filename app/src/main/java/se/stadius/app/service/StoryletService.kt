package se.stadius.app.service

import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request
import ru.gildor.coroutines.okhttp.await
import se.stadius.app.models.Storylet

class StoryletService {
    suspend fun getStorylet(urlString : String): Storylet? {
        val client = OkHttpClient.Builder().build()
        val request = Request.Builder()
            .url(urlString)
            .build()

        val result = client.newCall(request).await()
        if (result.code == 200) {
            val gson = Gson()
            val body = result.body!!.string()
            return gson.fromJson(body, Storylet::class.java)
        }
        return null
    }

}
