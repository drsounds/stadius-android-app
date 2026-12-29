package se.stadius.app.service.spacify

import android.content.Context
import android.net.Uri
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import se.stadius.app.BuildConfig
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Where Space Play finds Spacify, from the build (see the spaceplay flavor in app/build.gradle). */
object SpacifyConfig {
    /** Spacify's Supabase stack, e.g. https://db.spacify.se. */
    val dbUrl: String get() = BuildConfig.SPACIFY_DB_URL.trimEnd('/')

    /** The app API (OAuth and /entities): db.spacify.se/functions/v1/app-api. */
    val appApiUrl: String get() = "$dbUrl/functions/v1/app-api"

    /** The app router (apps' functions, e.g. the content app's video uploads): db.spacify.se/functions/v1/app-router. */
    val appRouterUrl: String get() = "$dbUrl/functions/v1/app-router"

    /** The site whose public entities signed-out users browse (public_entity_search's p_domain). */
    val siteDomain: String get() = BuildConfig.SPACIFY_SITE_DOMAIN

    /** The database's publishable (anon) key, for public reads. */
    val publishableKey: String get() = BuildConfig.SPACIFY_PUBLISHABLE_KEY

    val oauthClientId: String get() = BuildConfig.SPACIFY_OAUTH_CLIENT_ID
    val redirectUri: String get() = BuildConfig.SPACIFY_OAUTH_REDIRECT_URI
}

/** A failed call to Spacify, with its HTTP status (0 when it never got an answer). */
class SpacifyApiException(val status: Int, message: String) : IOException(message)

/**
 * The two ways Space Play reads Spacify:
 *
 *  - public: PostgREST RPCs with the publishable key, open to everyone -
 *    public_entity_search() and public_program() (migration
 *    20261215080000_public_programs.sql in drsounds/spacify);
 *  - signed in: the app API's /entities operations with the user's OAuth
 *    access token (see [SpacifyAuth]), which reach their own (and their
 *    workspaces') shows, episodes and videos under row level security.
 */
class SpacifyApi(private val context: Context) {
    val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        })
        .build()

    private val jsonType = "application/json".toMediaType()

    // ---------------------------------------------------------------------
    // Public (no account)
    // ---------------------------------------------------------------------

    /** Calls the database function [name] as anon with [args]; null when the key is missing or it answers null. */
    suspend fun rpc(name: String, args: JsonObject): JsonElement? {
        if (SpacifyConfig.publishableKey.isBlank()) return null
        val request = Request.Builder()
            .url("${SpacifyConfig.dbUrl}/rest/v1/rpc/$name")
            .header("apikey", SpacifyConfig.publishableKey)
            .post(args.toString().toRequestBody(jsonType))
            .build()
        return execute(request)?.takeUnless { it.isJsonNull }
    }

    /** public_program(): a public show (with seasons and episodes), season, episode or video. */
    suspend fun publicProgram(type: String, key: String): JsonObject? =
        rpc("public_program", JsonObject().apply {
            addProperty("p_type", type)
            addProperty("p_key", key)
        })?.takeIf { it.isJsonObject }?.asJsonObject

    /**
     * public_play_channels(): every public Play channel (virtual live channel) with what it airs,
     * its broadcasts around now and its break screen (migrations 20261215160000_public_play_channels.sql
     * and 20261217120000_scheduled_play_broadcasts.sql in drsounds/spacify).
     */
    suspend fun publicPlayChannels(limit: Int = 50): List<JsonObject> =
        rpc("public_play_channels", JsonObject().apply { addProperty("p_limit", limit) })?.objects()
            // No answer at all: no publishable key in this build, or a server without the function.
            ?: throw SpacifyApiException(404, "public_play_channels")

    /** public_play_channel(): one public Play channel by uuid, slug or identifier, or null. */
    suspend fun publicPlayChannel(key: String): JsonObject? =
        rpc("public_play_channel", JsonObject().apply { addProperty("p_key", key) })
            ?.takeIf { it.isJsonObject }?.asJsonObject

    /**
     * public_play_bug(): the bug the players draw over the picture (image, width and x/y in pt;
     * migration 20261218120000_play_bug_overlay.sql in drsounds/spacify), or null without an answer.
     */
    suspend fun publicPlayBug(): JsonObject? =
        rpc("public_play_bug", JsonObject())?.takeIf { it.isJsonObject }?.asJsonObject

    /**
     * public_content_categories(): the top public content categories (genres and themes, each with
     * a colour), by position and name (migration 20261216120000_content_categories.sql in
     * drsounds/spacify).
     */
    suspend fun publicContentCategories(limit: Int = 100): List<JsonObject> =
        rpc("public_content_categories", JsonObject().apply { addProperty("p_limit", limit) })?.objects()
            ?: throw SpacifyApiException(404, "public_content_categories")

    /**
     * public_content_category(): one public category by uuid, slug or identifier, with its sub
     * categories and the public shows and episodes/videos filed under it, or null.
     */
    suspend fun publicContentCategory(key: String): JsonObject? =
        rpc("public_content_category", JsonObject().apply { addProperty("p_key", key) })
            ?.takeIf { it.isJsonObject }?.asJsonObject

    /**
     * public_verticals(): the published verticals of a public show or episode ([type] "show" or
     * "episode"), newest first (migration 20261220200000_verticals.sql in drsounds/spacify); empty on
     * a server without the function.
     */
    suspend fun publicVerticals(type: String, key: String, limit: Int = 60): List<JsonObject> =
        rpc("public_verticals", JsonObject().apply {
            addProperty("p_type", type)
            addProperty("p_key", key)
            addProperty("p_limit", limit)
        })?.objects().orEmpty()

    /** public_vertical(): one public vertical by uuid, slug or identifier, with its `feed`, or null. */
    suspend fun publicVertical(key: String): JsonObject? =
        rpc("public_vertical", JsonObject().apply { addProperty("p_key", key) })
            ?.takeIf { it.isJsonObject }?.asJsonObject

    /**
     * public_concerts(): every public concert that hasn't ended, first to start on top, with its
     * public performers (migration 20261227120000_concerts.sql in apps/spacify).
     */
    suspend fun publicConcerts(limit: Int = 100): List<JsonObject> =
        rpc("public_concerts", JsonObject().apply { addProperty("p_limit", limit) })?.objects()
            ?: throw SpacifyApiException(404, "public_concerts")

    /** public_concert(): one public concert by uuid, slug or identifier, also once it has ended, or null. */
    suspend fun publicConcert(key: String): JsonObject? =
        rpc("public_concert", JsonObject().apply { addProperty("p_key", key) })
            ?.takeIf { it.isJsonObject }?.asJsonObject

    /** public_entity_search(): public entities' cards whose title or description has [query] (all when blank). */
    suspend fun publicSearch(query: String, type: String?, limit: Int = 50): List<JsonObject> =
        rpc("public_entity_search", JsonObject().apply {
            addProperty("p_domain", SpacifyConfig.siteDomain)
            addProperty("p_query", query)
            if (type != null) addProperty("p_type", type)
            addProperty("p_limit", limit)
        })?.objects().orEmpty()

    // ---------------------------------------------------------------------
    // Signed in (app API)
    // ---------------------------------------------------------------------

    val isSignedIn: Boolean get() = SpacifyAuth.isSignedIn(context)

    /** GET [path] on the app API (e.g. "/me"); null when signed out or not found. */
    suspend fun appGet(path: String, query: Map<String, String> = emptyMap()): JsonElement? {
        val url = Uri.parse(SpacifyConfig.appApiUrl + path).buildUpon().apply {
            query.forEach { (key, value) -> appendQueryParameter(key, value) }
        }.build().toString()
        return appCall { Request.Builder().url(url).header("Authorization", "Bearer $it").get().build() }
    }

    /** POST [body] to [path] on the app API; null when signed out or not found. */
    suspend fun appPost(path: String, body: JsonObject): JsonElement? =
        appCall {
            Request.Builder().url(SpacifyConfig.appApiUrl + path)
                .header("Authorization", "Bearer $it")
                .post(body.toString().toRequestBody(jsonType))
                .build()
        }

    /** PATCH [body] to [path] on the app API; null when signed out or not found. */
    suspend fun appPatch(path: String, body: JsonObject): JsonElement? =
        appCall {
            Request.Builder().url(SpacifyConfig.appApiUrl + path)
                .header("Authorization", "Bearer $it")
                .patch(body.toString().toRequestBody(jsonType))
                .build()
        }

    /** DELETE [path] on the app API; null when signed out or not found. */
    suspend fun appDelete(path: String): JsonElement? =
        appCall {
            Request.Builder().url(SpacifyConfig.appApiUrl + path)
                .header("Authorization", "Bearer $it")
                .delete()
                .build()
        }

    /**
     * Runs the app function [app]/[name] (declared in that Spacify app's manifest)
     * with [input] through the app router, as the signed-in user; null when signed out.
     */
    suspend fun callFunction(app: String, name: String, input: JsonObject): JsonElement? =
        appCall {
            Request.Builder()
                .url("${SpacifyConfig.appRouterUrl}/apps/${Uri.encode(app)}/functions/${Uri.encode(name)}")
                .header("Authorization", "Bearer $it")
                .post(input.toString().toRequestBody(jsonType))
                .build()
        }

    /** The user's entity [uri] (spacify:<type>:<id>) with its references; null if they can't read it. */
    suspend fun entity(uri: String): JsonObject? =
        appGet("/entities/" + Uri.encode(uri))?.takeIf { it.isJsonObject }?.asJsonObject

    /**
     * The user's entities of [type] whose [field] is [value], ordered by [orderBy].
     * entity_api_list() answers a page, {type, items, has_more, offset}, not a bare list.
     */
    suspend fun entitiesWhere(type: String, field: String?, value: String?, orderBy: String? = null, limit: Int = 100, descending: Boolean? = null): List<JsonObject> =
        appPost("/entities/query", JsonObject().apply {
            addProperty("type", type)
            if (field != null && value != null) {
                add("conditions", JsonArray().apply {
                    add(JsonObject().apply {
                        addProperty("field", field)
                        addProperty("op", "eq")
                        addProperty("value", value)
                    })
                })
            }
            if (orderBy != null) addProperty("order_by", orderBy)
            if (descending != null) addProperty("descending", descending)
            addProperty("limit", limit)
        })?.pageItems().orEmpty()

    private suspend fun appCall(build: (token: String) -> Request): JsonElement? {
        val token = SpacifyAuth.accessToken(context, http) ?: return null
        return try {
            execute(build(token))
        } catch (e: SpacifyApiException) {
            if (e.status != 401) throw e
            // Revoked or expired early: renew once and retry.
            val renewed = SpacifyAuth.accessToken(context, http, forceRefresh = true) ?: return null
            execute(build(renewed))
        }
    }

    /** Runs [request]: the JSON answer, null on 404, or a [SpacifyApiException]. */
    private suspend fun execute(request: Request): JsonElement? = withContext(Dispatchers.IO) {
        http.newCall(request).execute().use { response ->
            if (response.code == 404) return@use null
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                // The API's own words when it gives any ({"message": ...} or {"error": ...}).
                val said = try {
                    JsonParser.parseString(text).takeIf { it.isJsonObject }?.asJsonObject?.let { it.str("message") ?: it.str("error") }
                } catch (e: Exception) {
                    null
                }
                throw SpacifyApiException(response.code, said ?: "${request.url.encodedPath}: ${response.code}")
            }
            if (text.isBlank()) null else JsonParser.parseString(text)
        }
    }
}

internal fun JsonElement.objects(): List<JsonObject> =
    if (isJsonArray) asJsonArray.filter { it.isJsonObject }.map { it.asJsonObject } else emptyList()

/** The rows of a page ({items: [...]}) or of a bare list. */
internal fun JsonElement.pageItems(): List<JsonObject> =
    if (isJsonObject) asJsonObject.list("items") else objects()

/** The string at [key], or null when it's missing or JSON null. */
internal fun JsonObject.str(key: String): String? =
    get(key)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotEmpty() }

internal fun JsonObject.obj(key: String): JsonObject? =
    get(key)?.takeIf { it.isJsonObject }?.asJsonObject

internal fun JsonObject.long(key: String): Long? =
    get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asLong

internal fun JsonObject.list(key: String): List<JsonObject> = get(key)?.objects().orEmpty()
