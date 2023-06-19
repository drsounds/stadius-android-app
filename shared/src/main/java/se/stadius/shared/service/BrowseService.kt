package se.stadius.shared.service

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import ru.gildor.coroutines.okhttp.await
import se.stadius.shared.models.CanvasObject
import se.stadius.shared.models.Storylet

class BrowseService {
    fun getBrowse(urlString : String): CanvasObject? {
        val client = OkHttpClient.Builder().build()
        val request = Request.Builder()
            .url(urlString)
            .build()

        val result = client.newCall(request).execute()
        if (result.code == 200) {
            val gson = Gson()
            val body = result.body!!.string()
            return gson.fromJson(body, CanvasObject::class.java)
        }
        return null
    }
}
