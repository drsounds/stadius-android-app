package se.stadius.app.features.login

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.service.StadiusServices
import se.stadius.app.service.*

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    var user : MutableLiveData<User> = MutableLiveData(null)
    var accessToken : MutableLiveData<String> = MutableLiveData(null)
    var loginStatus : MutableLiveData<LoginStatus> = MutableLiveData(LoginStatus.READY)
    var isLoggingIn : MutableLiveData<Boolean> = MutableLiveData(false)
    fun logout(context: Context) {
        saveAccessToken(null, context)
        accessToken.value = null
        user.value = null
    }
    fun loadActiveSession(context: Context) {
        val service = StadiusServices.account(context)
        val accessTokenResult = getAccessToken(context)
        accessToken.value = accessTokenResult
        viewModelScope.launch {
            val userResult = service.getMe()

            launch(Dispatchers.Main) {
                user.value = userResult
            }
        }
    }
    fun login(username: String, password: String) {
        val context = getApplication<Application>()
        val stadiusService = StadiusServices.account(
            context
        )
        loginStatus.value = LoginStatus.PROCESSING
        isLoggingIn.value = true
        viewModelScope.launch {
            val accessTokenResult = stadiusService.login(username, password)
            GlobalScope.launch(Dispatchers.Main) {
                if (accessTokenResult != null) {
                    saveAccessToken(accessTokenResult, context)
                    accessToken.value = accessTokenResult
                    loadActiveSession(context)
                    loginStatus.value = LoginStatus.SUCCESS
                    Toast.makeText(context, R.string.login_successful, Toast.LENGTH_LONG).show()

                } else {
                    loginStatus.value = LoginStatus.ERROR
                }
                isLoggingIn.value = false
            }
        }

    }
}