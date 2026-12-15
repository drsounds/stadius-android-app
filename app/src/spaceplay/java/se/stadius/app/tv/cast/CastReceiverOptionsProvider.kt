package se.stadius.app.tv.cast

import android.content.Context
import com.google.android.gms.cast.tv.CastReceiverOptions
import com.google.android.gms.cast.tv.ReceiverOptionsProvider
import se.stadius.app.R

/** The TV app's Cast receiver options (the spaceplay manifest's RECEIVER_OPTIONS_PROVIDER_CLASS_NAME). */
class CastReceiverOptionsProvider : ReceiverOptionsProvider {
    override fun getOptions(context: Context): CastReceiverOptions =
        CastReceiverOptions.Builder(context)
            .setStatusText(context.getString(R.string.app_name))
            .build()
}
