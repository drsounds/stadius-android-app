package se.stadius.app.service

import android.content.Context
import retrofit2.Call
import retrofit2.Callback
import retrofit2.http.POST
import se.stadius.app.models.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


interface SpiritualService {
    @POST("/spirits")
    fun createSpirit() : Call<Result<Spirit>>
    @POST("/spiritual/sessions")
    fun createSession(body: CreateSessionBody) : Call<Result<SpiritualSession>>

}

class SpiritualClient() {
    private var service: SpiritualService
    var retrofit : Retrofit
    init {
        retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.nplay.se/api/")
            .build()
        service = retrofit.create(SpiritualService::class.java)

    }
    fun createSpirit(callback: Callback<se.stadius.app.models.Result<Spirit>>) {
        service.createSpirit().enqueue(callback)
    }
    fun createSpiritualSession(spirit_id: String, callback: Callback<Result<SpiritualSession>>) {
        service.createSession(CreateSessionBody(spirit_id = spirit_id))
    }
}

fun getSavedSpiritId(context: Context): String? {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)
    return prefs.getString("spiritId", null)
}
fun saveSpiritId(spiritId : String, context : Context) {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)

    with (prefs.edit()) {
        putString("spiritId", spiritId)
        apply()
    }
}
fun getSavedSpiritualSessionId(context: Context): String? {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)
    return prefs.getString("spiritualSessionId", null)
}
fun saveSpiritualSessionId(spiritId : String, context : Context) {
    val prefs = context.getSharedPreferences("stadius", Context.MODE_PRIVATE)
    with (prefs.edit()) {
        putString("spiritualSessionId", spiritId)
        apply()
    }
}