package se.stadius.app.features.login

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.createStadiusService
import se.stadius.app.service.User

class LoginViewModel : ViewModel() {
    var user : MutableLiveData<User> = MutableLiveData(null)
    var loginStatus : MutableLiveData<LoginStatus> = MutableLiveData(LoginStatus.READY)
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

                }
            } else {
                loginStatus.value = LoginStatus.ERROR
            }
        }

    }
    fun register(email: String, username: String, password: String, context: Context) {

    }
    fun logout() {

    }
}