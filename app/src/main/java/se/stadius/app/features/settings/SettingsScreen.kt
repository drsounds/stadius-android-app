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
import se.stadius.app.utils.navigateStadiusUri

@Composable
fun SettingsScreen(navController: NavController, model: SettingsViewModel) {
    val plugins by model.plugins.observeAsState(emptyList())
    val services by model.services.observeAsState(emptyList())
    val quickLinks by model.quickLinks.observeAsState(emptyList())
    val context = LocalContext.current
    LaunchedEffect(model) {
        model.refresh()
    }
    SettingsView(
        plugins = plugins,
        services = services,
        quickLinks = quickLinks,
        onPluginEnabledChanged = { plugin, enabled -> model.setPluginEnabled(plugin.id, enabled) },
        onBackClicked = { navController.popBackStack() },
        onServiceEnabledChanged = { service, enabled -> model.setEnabled(service.id, enabled) },
        onSignInClicked = { service -> launchServiceSignIn?.invoke(service.id) },
        onPasswordLogin = { service, username, password -> model.login(service.id, username, password) },
        onSignOutClicked = { service -> model.signOut(service.id) },
        onQuickLinkClicked = { link -> navigateStadiusUri(navController, link.uri, context) },
        onAppPreferencesClicked = {
            context.startActivity(Intent(context, ConfigActivity::class.java))
        }
    )
}
