package se.stadius.app.features.login

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.createStadiusService
import se.stadius.app.service.*

class LoginViewModel : ViewModel() {
    var user : MutableLiveData<User> = MutableLiveData(null)
    var accessToken : MutableLiveData<String> = MutableLiveData(null)
    var loginStatus : MutableLiveData<LoginStatus> = MutableLiveData(LoginStatus.READY)
    fun logout(context: Context) {
        saveAccessToken(null, context)
        accessToken.value = null
        user.value = null
    }
    fun loadActiveSession(context: Context) {
        val service = createStadiusService(context)
        val accessTokenResult = getAccessToken(context)
        accessToken.value = accessTokenResult
        viewModelScope.launch {
            val userResult = service.getMe()

            launch(Dispatchers.Main) {
                user.value = userResult
            }
        }
    }
    fun login(username: String, password: String, context: Context) {
        val stadiusService = createStadiusService(
            context
        )
        loginStatus.value = LoginStatus.PROCESSING
        viewModelScope.launch {
            val accessToken = stadiusService.login(username, password)
            if (accessToken != null) {
                launch(Dispatchers.Main) {
                    saveAccessToken(accessToken, context)
                    loadActiveSession(context)
                    loginStatus.value = LoginStatus.SUCCESS
                }
            } else {
                loginStatus.value = LoginStatus.ERROR
            }
        }

    }
    fun register(email: String, username: String, password: String, context: Context) {

    }
}