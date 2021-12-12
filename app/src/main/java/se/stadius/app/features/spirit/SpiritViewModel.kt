package se.stadius.app.features.spirit

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import se.stadius.app.models.Spirit
import se.stadius.app.models.Result
import se.stadius.app.models.SpiritualSession
import se.stadius.app.service.*

class SpiritViewModel : ViewModel() {
    private var spiritualClient: SpiritualClient
    var spiritId : MutableLiveData<String?> = MutableLiveData(null)
    var sessionId : MutableLiveData<String?> = MutableLiveData(null)
    init {
        spiritualClient = SpiritualClient()
    }
    @DelicateCoroutinesApi
    fun createSpiritualSession(context : Context) {
        spiritualClient.createSpiritualSession(spiritId.value!!, object : Callback<Result<SpiritualSession>> {
            override fun onResponse(
                call: Call<Result<SpiritualSession>>,
                response: Response<Result<SpiritualSession>>
            ) {
                Log.e("status", response.code().toString());
                sessionId.value = response.body()!!.data!!.access_token
                GlobalScope.launch(Dispatchers.Main) {
                    saveSpiritualSessionId(sessionId.value!!, context)
                }
            }

            override fun onFailure(call: Call<Result<SpiritualSession>>, t: Throwable) {
                TODO("Not yet implemented")
            }

        })
    }
    @DelicateCoroutinesApi
    fun createSpirit(context: Context) {
        spiritualClient.createSpirit(object : Callback<Result<Spirit>> {
            override fun onResponse(
                call: Call<Result<Spirit>>,
                response: Response<Result<Spirit>>
            ) {
                GlobalScope.launch(Dispatchers.Main) {
                    if (response.body() != null && response.body()!!.data != null) {
                        spiritId.value = response.body()!!.data!!.id
                        if (spiritId.value != null) {
                            GlobalScope.launch(Dispatchers.Main) {
                                saveSpiritId(spiritId.value!!, context)
                                createSpiritualSession(context)
                            }
                        }
                    }
                }
            }

            override fun onFailure(call: Call<Result<Spirit>>, t: Throwable) {
                t.printStackTrace()
            }

        })
    }
    @DelicateCoroutinesApi
    fun loadSpirits(context: Context) {
        spiritId.value = getSavedSpiritId(context)
        sessionId.value = getSavedSpiritualSessionId(context)
        if (spiritId.value == null) {
            createSpirit(context)
        } else if (sessionId.value == null) {
            createSpiritualSession(context)
        }
    }

}