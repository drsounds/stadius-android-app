package se.stadius.app

import android.app.Application
import se.stadius.app.tv.cast.TvCastReceiver

/** Space Play's Application: on a TV it starts the Cast receiver (Cast Connect, [TvCastReceiver]). */
class SpacePlayApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        TvCastReceiver.init(this)
    }
}
