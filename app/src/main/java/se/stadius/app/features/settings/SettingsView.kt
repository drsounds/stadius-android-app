package se.stadius.app.features.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.annotation.ExperimentalCoilApi
import GenericDialog
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.plugin.PluginSource
import se.stadius.app.service.StadiusAuthMethod
import se.stadius.app.ui.component.*

/**
 * Settings: the plugins (enable/disable), the services they registered
 * (enable/disable, sign in/out of each), the quick links their Concepts and
 * Features contributed, and a link to the app's preferences.
 */
@Composable
fun SettingsView(
    plugins: List<PluginState>,
    services: List<ServiceState>,
    quickLinks: List<QuickLinkState>,
    onPluginEnabledChanged: (PluginState, Boolean) -> Unit,
    onBackClicked: () -> Unit,
    onServiceEnabledChanged: (ServiceState, Boolean) -> Unit,
    onSignInClicked: (ServiceState) -> Unit,
    onPasswordLogin: (ServiceState, String, String) -> Unit,
    onSignOutClicked: (ServiceState) -> Unit,
    onQuickLinkClicked: (QuickLinkState) -> Unit,
    onAppPreferencesClicked: () -> Unit
) {
    // The password service being signed in to, while its dialog is open.
    var passwordLoginService by remember { mutableStateOf<ServiceState?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize(1f)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClicked) {
                Icon(
                    painter = painterResource(id = R.drawable.arrow_back),
                    contentDescription = null,
                    tint = getForegroundColor()
                )
            }
            LabelText(
                text = stringResource(R.string.settings),
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionHeader(stringResource(R.string.settings_services))
            LabelText(
                text = stringResource(R.string.settings_services_description),
                maxLines = 3
            )
            for (service in services) {
                ServiceSettings(
                    service = service,
                    onEnabledChanged = { enabled -> onServiceEnabledChanged(service, enabled) },
                    onSignInClicked = {
                        if (service.authMethod == StadiusAuthMethod.PASSWORD) {
                            passwordLoginService = service
                        } else {
                            onSignInClicked(service)
                        }
                    },
                    onSignOutClicked = { onSignOutClicked(service) }
                )
                HorizontalDivider()
            }

            SectionHeader(stringResource(R.string.settings_plugins))
            LabelText(
                text = stringResource(R.string.settings_plugins_description),
                maxLines = 3
            )
            for (plugin in plugins) {
                PluginSettings(
                    plugin = plugin,
                    onEnabledChanged = { enabled -> onPluginEnabledChanged(plugin, enabled) }
                )
                HorizontalDivider()
            }

            if (quickLinks.isNotEmpty()) {
                SectionHeader(stringResource(R.string.settings_quick_links))
                LabelText(
                    text = stringResource(R.string.settings_quick_links_description),
                    maxLines = 3
                )
                for (link in quickLinks) {
                    ButtonRow(
                        onClick = { onQuickLinkClicked(link) },
                        label = "${link.featureName}: ${link.label}"
                    )
                }
            }

            SectionHeader(stringResource(R.string.settings_general))
            BorderedButton(
                label = stringResource(R.string.settings_app_preferences),
                onClick = onAppPreferencesClicked,
                modifier = Modifier.fillMaxWidth(1f)
            )
            Spacer(modifier = Modifier.size(24.dp))
        }
    }

    passwordLoginService?.let { service ->
        PasswordLoginDialog(
            service = service,
            onDismissRequest = { passwordLoginService = null },
            onLogin = { username, password ->
                passwordLoginService = null
                onPasswordLogin(service, username, password)
            }
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    LabelText(
        text = text,
        fontSize = MaterialTheme.typography.titleMedium.fontSize,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 16.dp)
    )
}

@Composable
private fun PluginSettings(
    plugin: PluginState,
    onEnabledChanged: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth(1f)
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            LabelText(text = plugin.name, fontWeight = FontWeight.Bold)
            LabelText(
                text = stringResource(
                    if (plugin.source == PluginSource.BUILTIN) R.string.plugin_source_builtin
                    else R.string.plugin_source_installed
                ),
                color = getForegroundColor().copy(alpha = 0.6f)
            )
        }
        Switch(
            checked = plugin.enabled,
            onCheckedChange = onEnabledChanged
        )
    }
}

@OptIn(ExperimentalCoilApi::class)
@Composable
private fun ServiceSettings(
    service: ServiceState,
    onEnabledChanged: (Boolean) -> Unit,
    onSignInClicked: () -> Unit,
    onSignOutClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(1f)
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                LabelText(text = service.name, fontWeight = FontWeight.Bold)
                LabelText(
                    text = service.capabilities.map { stringResource(it.labelResource()) }.joinToString(" · "),
                    color = getForegroundColor().copy(alpha = 0.6f)
                )
            }
            Switch(
                checked = service.enabled,
                onCheckedChange = onEnabledChanged
            )
        }

        if (service.enabled && service.authMethod != StadiusAuthMethod.NONE) {
            val user = service.user
            when {
                service.authStatus == ServiceAuthStatus.PROCESSING -> {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
                user != null -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (user.imageUrl.isNotBlank()) {
                            WebImage(
                                url = user.imageUrl,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )
                        }
                        LabelText(text = stringResource(R.string.signed_in_to_service_as, user.username))
                    }
                    service.signedInNote?.let { note ->
                        LabelText(text = stringResource(note), maxLines = 3)
                    }
                    BorderedButton(
                        label = stringResource(R.string.sign_out_of_service, service.name),
                        onClick = onSignOutClicked,
                        modifier = Modifier.fillMaxWidth(1f)
                    )
                }
                else -> {
                    FilledButton(
                        label = stringResource(R.string.sign_in_to_service, service.name),
                        onClick = onSignInClicked,
                        modifier = Modifier.fillMaxWidth(1f)
                    )
                }
            }
            if (service.authStatus == ServiceAuthStatus.ERROR) {
                InfoBanner(
                    type = InfoType.ERROR,
                    text = stringResource(R.string.service_sign_in_error, service.name),
                    modifier = Modifier.fillMaxWidth(1f)
                )
            }
        }
    }
}

private fun ServiceCapability.labelResource(): Int = when (this) {
    ServiceCapability.SHOWS -> R.string.service_capability_shows
    ServiceCapability.BROWSE -> R.string.service_capability_browse
    ServiceCapability.LIBRARY -> R.string.service_capability_library
    ServiceCapability.PLAYLIST -> R.string.service_capability_playlist
    ServiceCapability.MUSIC -> R.string.service_capability_music
    ServiceCapability.SOCIAL -> R.string.service_capability_social
}

@Composable
private fun PasswordLoginDialog(
    service: ServiceState,
    onDismissRequest: () -> Unit,
    onLogin: (String, String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    GenericDialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LabelText(
                text = stringResource(R.string.sign_in_to_service, service.name),
                fontWeight = FontWeight.Bold
            )
            TextInput(
                value = username,
                onValueChange = { username = it },
                placeholder = { LabelText(text = stringResource(R.string.username)) },
                modifier = Modifier.fillMaxWidth(1f)
            )
            TextInput(
                value = password,
                onValueChange = { password = it },
                visualTransformation = PasswordVisualTransformation(),
                placeholder = { LabelText(text = stringResource(R.string.password)) },
                modifier = Modifier.fillMaxWidth(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BorderedButton(
                    label = stringResource(R.string.cancel),
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f)
                )
                FilledButton(
                    label = stringResource(R.string.login),
                    onClick = { onLogin(username, password) },
                    disabled = username.isBlank() || password.isBlank(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
