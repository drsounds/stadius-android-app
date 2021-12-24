package se.stadius.app.service

import android.content.Context
import com.facebook.stetho.okhttp3.StethoInterceptor
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import se.stadius.app.models.*

interface StadiusService {
    @GET("/api/spirit/me/favorites")
    fun getFavorites(@Query("q") q : String) : Call<Results<Favorite>>
    @POST("/api/spirit/me/favorites")
    fun toggleCreateFavorite(@Body body : CreateFavoriteBody) : Call<Result<Favorite>>
    @DELETE("/api/spirit/me/favorites/{id}")
    fun deleteFavorite(@Path("id") id : String) : Call<Result<Favorite>>
    @GET("/api/show/id")
    fun getShow(@Query("id") id : String, @Query("refresh") refresh : String) : Call<Result<Show>>
    @GET("/api/episode/id")
    fun getEpisode(@Query("id") id : String, @Query("refresh") refresh : String) : Call<Result<Episode>>
    @GET("/api/search")
    fun search(@Query("q") q : String, @Query("type") type : String? = null) : Call<Results<Node>>
}


class StadiusClient(context: Context) {
    private var service: StadiusService
    var retrofit : Retrofit
    init {
        val okHttpClient : OkHttpClient = OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
            val spiritualToken = getSavedSpiritualSessionId(context)
            val newRequest : Request = chain.request().newBuilder()
                .addHeader("X-API-Key", "gDNz8Fyba3TeaG3p")

                .header("x-api-key", "gDNz8Fyba3TeaG3p")
                .header("x-product-sku", "aquatify")

                .addHeader("Authorization", "Bearer $spiritualToken")
                .build();
            chain.proceed(newRequest);
        }).addNetworkInterceptor(StethoInterceptor()).build()
        retrofit = Retrofit.Builder()
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.nplay.se/api/")
            .build().also { retrofit = it }
        service = retrofit.create(StadiusService::class.java)
    }
    fun getFavorites(q: String, callback: Callback<Results<Favorite>>) {
        service.getFavorites(q).enqueue(callback)
    }
    fun getShow(id: String, refresh : Boolean = false, callback: Callback<Result<Show>>) {
        var strRefresh = "false"
        if (refresh) {
            strRefresh = "true"
        }
        service.getShow(id, strRefresh).enqueue(callback)
    }
    fun search(q: String, type: String? = null, callback: Callback<Results<Node>>) {
        service.search(q, type).enqueue(callback)
    }
    fun getEpisode(id: String, refresh : Boolean = false, callback: Callback<Result<Episode>>) {
        var strRefresh = "false"
        if (refresh) {
            strRefresh = "true"
        }
        service.getEpisode(id, strRefresh).enqueue(callback)
    }
    fun toggleCreateFavorite(uri: String, callback: Callback<Result<Favorite>>) {
        service.toggleCreateFavorite(CreateFavoriteBody(uri=uri)).enqueue(callback)
    }

}