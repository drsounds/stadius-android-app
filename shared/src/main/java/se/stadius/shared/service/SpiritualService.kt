package se.stadius.shared.service

import android.content.Context
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.http.POST
import se.stadius.shared.models.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body

interface SpiritualService {
    @POST("/api/spirits")
    fun createSpirit() : Call<Result<Spirit>>
    @POST("/api/spiritual/sessions")
    fun createSession(@Body body: CreateSessionBody) : Call<Result<SpiritualSession>>

}

class SpiritualClient() {
    private var service: SpiritualService
    var retrofit : Retrofit
    init {
        val okHttpClient : OkHttpClient = OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
            val newRequest : Request = chain.request().newBuilder()
                .addHeader("X-API-Key", "gDNz8Fyba3TeaG3p")
                .build();
            chain.proceed(newRequest);
        }).build()
        retrofit = Retrofit.Builder()
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.nplay.se/api/")
            .build()
        service = retrofit.create(SpiritualService::class.java)

    }
    fun createSpirit(callback: Callback<se.stadius.shared.models.Result<Spirit>>) {
        service.createSpirit().enqueue(callback)
    }
    fun createSpiritualSession(spirit_id: String, callback: Callback<Result<SpiritualSession>>) {
        service.createSession(CreateSessionBody(spirit_id = spirit_id)).enqueue(callback)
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