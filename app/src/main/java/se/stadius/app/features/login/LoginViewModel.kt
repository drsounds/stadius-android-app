package se.stadius.app.features.login

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.createStadiusService
import se.stadius.app.service.UserSession
import se.stadius.app.service.getUserSession
import se.stadius.app.service.saveUserSession

class LoginViewModel : ViewModel() {
    var session : MutableLiveData<UserSession> = MutableLiveData(null)
    var loginStatus : MutableLiveData<LoginStatus> = MutableLiveData(LoginStatus.READY)
    fun logout(context: Context) {
        saveUserSession(null, context)
        session.value = null
    }
    fun loadActiveSession(context: Context) {
        val session = getUserSession(context)
        this.session.value = session
    }
    fun login(username: String, password: String, context: Context) {
        val stadiusService = createStadiusService(
            context
        )
        loginStatus.value = LoginStatus.PROCESSING
        viewModelScope.launch {
            val result = stadiusService.login(username, password)
            if (result != null) {
                launch(Dispatchers.Main) {
                    loginStatus.value = LoginStatus.SUCCESS
                    saveUserSession(result.session, context)
                    session.value = result.session
                }
            } else {
                loginStatus.value = LoginStatus.ERROR
            }
        }

    }
    fun register(email: String, username: String, password: String, context: Context) {

    }
}