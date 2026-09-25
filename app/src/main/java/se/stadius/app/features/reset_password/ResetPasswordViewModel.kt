package se.stadius.app.features.reset_password

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import se.stadius.app.service.StadiusServices

class ResetPasswordViewModel(application: Application) : AndroidViewModel(application) {
    var isResetting: MutableLiveData<Boolean> = MutableLiveData(false)
    var isError: MutableLiveData<Boolean> = MutableLiveData(false)
    fun resetPassword(
        email: String
    ) {
        isResetting.value = true
        val service = StadiusServices.account(getApplication())
        viewModelScope.launch {
            service.resetPassword(email)
        }
    }
}