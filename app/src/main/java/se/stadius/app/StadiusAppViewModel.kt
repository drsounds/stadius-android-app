package se.stadius.app

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class StadiusAppViewModel : ViewModel() {
    val savedJsonToken : MutableLiveData<String> = MutableLiveData(null)

}