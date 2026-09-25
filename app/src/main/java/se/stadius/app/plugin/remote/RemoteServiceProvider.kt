package se.stadius.app.plugin.remote

import se.stadius.app.deeplink.DeepLink
import se.stadius.app.deeplink.ServiceProvider
import java.net.URI

/**
 * Makes spacify:service:<id>:... deep links resolve for a plugin service,
 * which is how its content is linked to (see PluginModelMapper).
 */
class RemoteServiceProvider(override val id: String, override val name: String) : ServiceProvider {
    override fun parseOriginalUrl(url: URI): DeepLink? = null
    override fun originalUrl(link: DeepLink): String? = null
}
