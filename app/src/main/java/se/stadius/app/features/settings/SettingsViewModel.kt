package se.stadius.app.features.settings

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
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

enum class ServiceCapability {
    SHOWS,
    BROWSE,
    LIBRARY,
    MUSIC,
    SOCIAL
}

fun capabilitiesOf(service: StadiusService): List<ServiceCapability> = listOfNotNull(
    ServiceCapability.SHOWS.takeIf { service is ShowStadiusService },
    ServiceCapability.BROWSE.takeIf { service is BrowseStadiusService },
    ServiceCapability.LIBRARY.takeIf { service is LibraryStadiusService },
    ServiceCapability.MUSIC.takeIf { service is MusicStadiusService },
    ServiceCapability.SOCIAL.takeIf { service is SocialStadiusService }
)

/**
 * Drives the Services section of Settings: every registered service (see
 * [StadiusServices]), which the user can enable/disable and sign in to or
 * out of one by one.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    val services: MutableLiveData<List<ServiceState>> = MutableLiveData(emptyList())

    private val context get() = getApplication<Application>()

    private fun service(id: String): StadiusService? = StadiusServices.get(context, id)

    /** (Re)loads every registered service and who is signed in to it. */
    fun load() {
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
