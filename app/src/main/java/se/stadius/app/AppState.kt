package se.stadius.app

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel


object AppState : ViewModel () {
    var backgroundColor : MutableLiveData<Color> = MutableLiveData(Color.Transparent)
}
