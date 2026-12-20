package se.stadius.app.service.spacify

import android.content.Context
import com.google.gson.JsonArray
import com.google.gson.JsonObject

/**
 * The signed-in user's roles on the site Space Play belongs to
 * ([SpacifyConfig.siteDomain], play.spacify.se), from Spacify's site roles
 * (drsounds/spacify migration 20261221120000_site_editorial_roles.sql).
 *
 * A site with editorial content on lets only its editors (members with the
 * `editorial` role, and its owner) add, change and delete its videos,
 * verticals, shows and Play channels with their broadcasts; the server
 * enforces it, and the app hides those actions from everyone else. Content
 * an editor makes from the app is put on the site ([putOnSite]).
 *
 * The answer is kept on the device so the "+" menu knows at once; [refresh]
 * asks again (on start and after signing in).
 */
object SpacifySites {
    const val ROLE_EDITORIAL = "editorial"

    private const val PREFS = "spacify_site_roles"
    private const val KEY_SITE_ID = "site_id"
    private const val KEY_EDITORIAL = "editorial"
    private const val KEY_ROLES = "roles"

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** The site's id, once known (null on a server without site roles, or a site without a row). */
    fun siteId(context: Context): String? = prefs(context).getString(KEY_SITE_ID, null)

    /** Whether the site has editorial content on. */
    fun siteIsEditorial(context: Context): Boolean = prefs(context).getBoolean(KEY_EDITORIAL, false)

    /** Whether the user is an editor of the site (its owner always is). */
    fun isEditor(context: Context): Boolean =
        prefs(context).getStringSet(KEY_ROLES, emptySet())?.contains(ROLE_EDITORIAL) == true

    /**
     * Whether the user may add and change content here: anywhere but on an
     * editorial site, and there only as one of its editors.
     */
    fun mayEditContent(context: Context): Boolean = !siteIsEditorial(context) || isEditor(context)

    /** Editors of an editorial site see and manage every editor's content, not just their own. */
    fun sharesContent(context: Context): Boolean = siteIsEditorial(context) && isEditor(context)

    /** Forgets the roles (on signing out). */
    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }

    /**
     * Asks Spacify for the user's roles on the site (the content app's
     * my_site_roles) and keeps them. Signed out, or on a server without site
     * roles, nothing is editorial. Returns whether the user may edit content.
     */
    suspend fun refresh(context: Context): Boolean {
        if (!SpacifyAuth.isSignedIn(context)) {
            clear(context)
            return true
        }
        val answer = try {
            SpacifyApi(context).callFunction("content", "my_site_roles", JsonObject().apply {
                addProperty("site", SpacifyConfig.siteDomain)
            })?.takeIf { it.isJsonObject }?.asJsonObject
        } catch (e: SpacifyApiException) {
            // 404: a server from before site roles. Anything else: keep what we knew.
            if (e.status != 404) return mayEditContent(context)
            null
        } catch (e: Exception) {
            return mayEditContent(context)
        }
        val site = answer?.list("items")?.firstOrNull()
        var editorial = site?.get("editorial")?.takeIf { it.isJsonPrimitive }?.asBoolean ?: false
        if (site == null && answer != null) {
            // Not a member: the site may still be editorial (then they may not edit here).
            editorial = try {
                SpacifyApi(context).rpc("site_is_editorial", JsonObject().apply { addProperty("p_site", SpacifyConfig.siteDomain) })
                    ?.takeIf { it.isJsonPrimitive }?.asBoolean ?: false
            } catch (e: Exception) {
                false
            }
        }
        val roles = site?.get("roles")?.takeIf { it.isJsonArray }?.asJsonArray
            ?.mapNotNull { it.takeIf { e -> e.isJsonPrimitive }?.asString }?.toSet().orEmpty()
        prefs(context).edit()
            .putString(KEY_SITE_ID, site?.str("site_id"))
            .putBoolean(KEY_EDITORIAL, editorial)
            .putStringSet(KEY_ROLES, roles)
            .apply()
        return mayEditContent(context)
    }

    /**
     * Puts the entity [uri] (a video, vertical, show or Play channel just
     * made) on the site when it's an editorial one and the user edits it, so
     * the site's other editors manage it too. Best effort.
     */
    suspend fun putOnSite(context: Context, uri: String) {
        if (!sharesContent(context)) return
        val site = siteId(context) ?: SpacifyConfig.siteDomain
        try {
            val api = SpacifyApi(context)
            val current = sitesOf(context, uri).map { it.siteId }
            if (site in current) return
            api.callFunction("content", "set_entity_sites", JsonObject().apply {
                addProperty("uri", uri)
                add("sites", JsonArray().apply { (current + site).distinct().forEach { add(it) } })
            })
        } catch (e: Exception) {
            // The row is still the user's; an editor can put it on the site from the web.
        }
    }

    /** A site an entity is on, and whether the user edits it. */
    data class EntitySite(val siteId: String, val name: String, val domain: String, val canEdit: Boolean)

    /** The sites [uri] is on (for an episode or broadcast: its show's or channel's). */
    suspend fun sitesOf(context: Context, uri: String): List<EntitySite> {
        val answer = try {
            SpacifyApi(context).callFunction("content", "list_entity_sites", JsonObject().apply { addProperty("uri", uri) })
                ?.takeIf { it.isJsonObject }?.asJsonObject
        } catch (e: SpacifyApiException) {
            if (e.status == 404) null else throw e
        } ?: return emptyList()
        return answer.list("items").mapNotNull { s ->
            EntitySite(
                siteId = s.str("site_id") ?: return@mapNotNull null,
                name = s.str("name").orEmpty(),
                domain = s.str("domain").orEmpty(),
                canEdit = s.get("can_edit")?.takeIf { it.isJsonPrimitive }?.asBoolean ?: false,
            )
        }
    }
}
