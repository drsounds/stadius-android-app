package se.stadius.plugin.sdk;

/**
 * The Binder interface a plugin APK exposes to the Stadius app (see
 * StadiusPluginService). Payloads are JSON, so the interface stays the same
 * as the plugin API grows; getApiVersion() tells the app what to expect.
 */
interface IStadiusPlugin {
    /** StadiusPluginContract.API_VERSION the plugin was built against. */
    int getApiVersion();

    /** The plugin and the services it provides, as a JSON PluginDescriptor. */
    String describe();

    /**
     * Calls [method] (see StadiusPluginContract) on the plugin's service
     * [serviceId] with a JSON object of arguments. Returns a JSON CallResult.
     */
    String call(String serviceId, String method, String argsJson);
}
