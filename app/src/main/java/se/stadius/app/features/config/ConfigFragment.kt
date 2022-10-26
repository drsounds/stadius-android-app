package se.stadius.app.features.config

import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import se.stadius.app.R
import se.stadius.app.themeViewModel

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class ConfigFragment : PreferenceFragmentCompat(),
    SharedPreferences.OnSharedPreferenceChangeListener {
    override fun onResume() {
        super.onResume()
        preferenceScreen.sharedPreferences!!.registerOnSharedPreferenceChangeListener(this)
    }

    override fun onPause() {
        super.onPause()
        preferenceScreen.sharedPreferences!!.unregisterOnSharedPreferenceChangeListener(this)
    }
    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)
    }

    override fun onSharedPreferenceChanged(preference: SharedPreferences?, newValue: String?) {
        //Log.v(preference.key, newValue!!.toString())
        themeViewModel.loadTheme(requireContext())

        Log.v("SharedPreferences", "changed")
    }
}