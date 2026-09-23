package se.stadius.app.service

import android.content.Context
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import se.stadius.app.models.*

interface StadiusClient {
    @GET("/api/spirit/me/favorites")
    fun getFavorites(@Query("q") q : String) : Call<Results<Favorite>>
    @POST("/api/spirit/me/favorites")
    fun toggleCreateFavorite(@Body body : CreateFavoriteBody) : Call<Result<Favorite>>
    @GET("/api/show/id")
    fun getShow(@Query("id") id : String, @Query("refresh") refresh : Boolean) : Call<Result<Show>>
    @GET("/api/episode/id")
    fun getEpisode(@Query("id") id : String, @Query("refresh") refresh : Boolean) : Call<Result<Episode>>
    @GET("/api/search")
    fun search(@Query("q") q : String, @Query("type") type : String? = null) : Call<Results<Node>>
    @GET("/api/view/{id}")
    fun getHub(@Path("id") id: String) : Call<Result<CanvasObject>>
}
class WebStadiusService(context: Context) : LegacyStadiusService() {
    private var service: StadiusClient
    var retrofit : Retrofit
    init {
        val okHttpClient : OkHttpClient = OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
            val spiritualToken = getSavedSpiritualSessionId(context)
            val newRequest : Request = chain.request().newBuilder()
                .addHeader("X-API-Key", "gDNz8Fyba3TeaG3p")
                .addHeader("Authorization", "Bearer $spiritualToken")
                .build();
            chain.proceed(newRequest);
        }).build()
        retrofit = Retrofit.Builder()
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.nplay.se/api/")
            .build().also { retrofit = it }
        service = retrofit.create(StadiusClient::class.java)
    }

    override fun login(username: String, password: String) : String? {
        return null
    }
    override fun search(q: String, type: String?) : MutableList<Node> {
        return service.search(q, type).execute().body()!!.data
    }
    override fun getHub(id: String): CanvasObject? {
        return service.getHub(id).execute().body()!!.data
    }
    override fun getFavorites(q: String) : MutableList<Favorite> {
        return service.getFavorites(q).execute().body()!!.data
    }
    override fun getShow(id: String, refresh : Boolean) : Show? {
        return service.getShow(id, refresh).execute().body()!!.data
    }
    override fun getEpisode(id: String, refresh : Boolean) : Episode? {
        return service.getEpisode(id, refresh).execute().body()!!.data
    }
    override fun toggleCreateFavorite(uri: String) : Favorite? {
        return service.toggleCreateFavorite(CreateFavoriteBody(uri=uri)).execute().body()!!.data
    }
}