package se.stadius.app.features.settings

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import se.stadius.app.features.config.ConfigActivity
import se.stadius.app.launchServiceSignIn

@Composable
fun SettingsScreen(navController: NavController, model: SettingsViewModel) {
    val plugins by model.plugins.observeAsState(emptyList())
    val services by model.services.observeAsState(emptyList())
    val context = LocalContext.current
    LaunchedEffect(model) {
        model.refresh()
    }
    SettingsView(
        plugins = plugins,
        services = services,
        onPluginEnabledChanged = { plugin, enabled -> model.setPluginEnabled(plugin.id, enabled) },
        onBackClicked = { navController.popBackStack() },
        onServiceEnabledChanged = { service, enabled -> model.setEnabled(service.id, enabled) },
        onSignInClicked = { service -> launchServiceSignIn?.invoke(service.id) },
        onPasswordLogin = { service, username, password -> model.login(service.id, username, password) },
        onSignOutClicked = { service -> model.signOut(service.id) },
        onAppPreferencesClicked = {
            context.startActivity(Intent(context, ConfigActivity::class.java))
        }
    )
}
