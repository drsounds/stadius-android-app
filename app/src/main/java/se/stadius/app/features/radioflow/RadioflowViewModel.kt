package se.stadius.app.features.radioflow

import android.content.Context
import android.media.AudioManager
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import kotlinx.coroutines.launch
import se.stadius.app.db
import se.stadius.app.models.MusicTrack
import se.stadius.app.playerViewModel
import se.stadius.app.repositories.ShowRepository

class RadioflowViewModel : ViewModel() {
    var isRadioflowActive : MutableLiveData<Boolean> = MutableLiveData(false)
    var musicTrack : MutableLiveData<MusicTrack?> = MutableLiveData(null)
    fun activateRadioflow() {
        isRadioflowActive.value = true
    }
    fun deactivateRadioFlow() {
        isRadioflowActive.value = false
    }
    fun setMusicTrack(musicTrack: MusicTrack) {
        this.musicTrack.value = musicTrack
    }
    fun getMusicTrack() : MusicTrack? {
        return this.musicTrack.value
    }
}