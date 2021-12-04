package se.stadius.app.features.player

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MiniPlayerViewModel : ViewModel() {
    var color : MutableLiveData<Color> = MutableLiveData(Color.Gray)
    var foreColor : MutableLiveData<Color> = MutableLiveData(Color.White)

}