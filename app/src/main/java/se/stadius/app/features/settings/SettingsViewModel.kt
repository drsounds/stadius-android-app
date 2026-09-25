package se.stadius.app.features.settings

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import se.stadius.app.plugin.NavRegistry
import se.stadius.app.plugin.PluginManager
import se.stadius.app.plugin.PluginSource
import se.stadius.app.service.*

enum class ServiceAuthStatus {
    READY,
    PROCESSING,
    ERROR
}

/** What Settings shows for one registered service. */
data class ServiceState(
    val id: String,
    val name: String,
    /** The service types it implements, e.g. [ShowStadiusService]. */
    val capabilities: List<ServiceCapability>,
    val enabled: Boolean,
    val authMethod: StadiusAuthMethod,
    val signedInNote: Int?,
    val user: User? = null,
    val authStatus: ServiceAuthStatus = ServiceAuthStatus.READY
)

/** What Settings shows for one plugin. */
data class PluginState(
    val id: String,
    val name: String,
    val source: PluginSource,
    val enabled: Boolean
)

/**
 * One tappable row in Settings' Quick Links section: a [se.stadius.app.plugin.NavEntry]
 * a plugin or one of its Concepts/Features registered (see [NavRegistry]),
 * together with the feature it came from, so entries can be grouped/labeled.
 */
data class QuickLinkState(
    val featureName: String,
    val label: String,
    val uri: String
)

enum class ServiceCapability {
    SHOWS,
    BROWSE,
    LIBRARY,
    PLAYLIST,
    MUSIC,
    SOCIAL
}

fun capabilitiesOf(service: StadiusService): List<ServiceCapability> = listOfNotNull(
    ServiceCapability.SHOWS.takeIf { service is ShowStadiusService },
    ServiceCapability.BROWSE.takeIf { service is BrowseStadiusService },
    ServiceCapability.LIBRARY.takeIf { service is LibraryStadiusService },
    ServiceCapability.PLAYLIST.takeIf { service is PlaylistStadiusService },
    ServiceCapability.MUSIC.takeIf { service is MusicStadiusService },
    ServiceCapability.SOCIAL.takeIf { service is SocialStadiusService }
)

/**
 * Drives the Plugins, Services and Quick Links sections of Settings: every
 * plugin (see [PluginManager]), which the user can enable/disable; every
 * service the active plugins registered (see [StadiusServices]), which the
 * user can enable/disable and sign in to or out of one by one; and every
 * nav entry an active plugin/Concept/Feature registered (see [NavRegistry]).
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    val plugins: MutableLiveData<List<PluginState>> = MutableLiveData(emptyList())
    val services: MutableLiveData<List<ServiceState>> = MutableLiveData(emptyList())
    val quickLinks: MutableLiveData<List<QuickLinkState>> = MutableLiveData(emptyList())

    private val context get() = getApplication<Application>()

    init {
        // Plugins come and go at runtime (enabled, installed, connected), so
        // follow them instead of loading once.
        viewModelScope.launch {
            PluginManager.changes.collect { load() }
        }
    }

    /** Looks for plugin apps installed or removed since the last look. */
    fun refresh() {
        PluginManager.refresh(context)
    }

    fun setPluginEnabled(id: String, enabled: Boolean) {
        PluginManager.setEnabled(context, id, enabled)
    }

    private fun service(id: String): StadiusService? = StadiusServices.get(context, id)

    /** (Re)loads every plugin and registered service, and who is signed in to each. */
    fun load() {
        plugins.value = PluginManager.all(context).map { plugin ->
            PluginState(
                id = plugin.id,
                name = plugin.name,
                source = plugin.source,
                enabled = PluginManager.isEnabled(context, plugin)
            )
        }
        quickLinks.value = NavRegistry.all.flatMap { feature ->
            feature.navEntries.map { entry -> QuickLinkState(feature.name, entry.label, entry.uri) }
        }
        services.value = StadiusServices.registered(context).map { service ->
            ServiceState(
                id = service.id,
                name = service.name,
                capabilities = capabilitiesOf(service),
                enabled = StadiusServices.isEnabled(context, service.id),
                authMethod = service.authMethod,
                signedInNote = service.signedInNote,
                authStatus = if (service.authMethod == StadiusAuthMethod.NONE) ServiceAuthStatus.READY else ServiceAuthStatus.PROCESSING
            )
        }
        for (state in services.value.orEmpty()) {
            if (state.authMethod == StadiusAuthMethod.NONE) continue
            viewModelScope.launch {
                val user = service(state.id)?.getCurrentUser()
                update(state.id) { it.copy(user = user, authStatus = ServiceAuthStatus.READY) }
            }
        }
    }

    fun setEnabled(id: String, enabled: Boolean) {
        StadiusServices.setEnabled(context, id, enabled)
        update(id) { it.copy(enabled = enabled) }
    }

    /** For [StadiusAuthMethod.EXTERNAL] services: the sign-in activity to launch. */
    fun signInIntent(id: String): Intent? = service(id)?.signInIntent()

    /** Call with the result of the [signInIntent] activity once it finishes. */
    fun completeSignIn(id: String, data: Intent?) {
        val service = service(id) ?: return
        signIn(id) { service.completeSignIn(data) }
    }

    /** For [StadiusAuthMethod.PASSWORD] services. */
    fun login(id: String, username: String, password: String) {
        val service = service(id) ?: return
        signIn(id) {
            // Not every service can describe its user; signing in still worked.
            service.login(username, password)?.let {
                service.getCurrentUser() ?: User(id = username, slug = username, username = username, imageUrl = "")
            }
        }
    }

    private fun signIn(id: String, block: suspend () -> User?) {
        update(id) { it.copy(authStatus = ServiceAuthStatus.PROCESSING) }
        viewModelScope.launch {
            val user = try {
                block()
            } catch (e: Exception) {
                null
            }
            update(id) {
                it.copy(
                    user = user,
                    authStatus = if (user != null) ServiceAuthStatus.READY else ServiceAuthStatus.ERROR
                )
            }
        }
    }

    fun signOut(id: String) {
        val service = service(id) ?: return
        viewModelScope.launch {
            service.logout()
            update(id) { it.copy(user = null, authStatus = ServiceAuthStatus.READY) }
        }
    }

    private fun update(id: String, transform: (ServiceState) -> ServiceState) {
        services.value = services.value.orEmpty().map { if (it.id == id) transform(it) else it }
    }
}
