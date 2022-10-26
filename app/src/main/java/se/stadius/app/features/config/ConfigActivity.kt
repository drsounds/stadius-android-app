package se.stadius.app.features.config

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import se.stadius.app.R

class ConfigActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preferences)
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.config_container, ConfigFragment())
            .commit()
    }
}