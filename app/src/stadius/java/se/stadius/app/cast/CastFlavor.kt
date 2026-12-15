package se.stadius.app.cast

import android.content.Context

/** Stadius doesn't cast (see [Cast]); Space Play's CastFlavor does. */
internal object CastFlavor {
    @Suppress("UNUSED_PARAMETER")
    fun controller(context: Context): CastController? = null
}
