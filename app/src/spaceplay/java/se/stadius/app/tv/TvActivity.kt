package se.stadius.app.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

/**
 * Space Play's entry point on Android TV and Google TV (the LEANBACK_LAUNCHER activity, with the
 * TV banner; see src/spaceplay/AndroidManifest.xml). Phones and tablets keep MainActivity: one APK
 * serves both, since the TV app runs on the same models and services ([SpacePlayTvApp]).
 */
class TvActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SpacePlayTvApp() }
    }
}
