package se.stadius.app.features.register

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import se.stadius.app.createStadiusService

class RegisterViewModel(application: Application) : AndroidViewModel(application) {
    var isRegistering: MutableLiveData<Boolean> = MutableLiveData(false)
    var isError: MutableLiveData<Boolean> = MutableLiveData(false)

    fun register(
        invitationCode: String,
        username: String,
        email: String,
        password: String
    ) {
        isRegistering.value = true
        viewModelScope.launch {
           val service = createStadiusService(getApplication())
           service.register(
               invitationCode,
               username,
               email,
               password
           )
       }
    }
}