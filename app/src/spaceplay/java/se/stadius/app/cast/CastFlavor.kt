package se.stadius.app.cast

import android.content.Context

/** Space Play casts with Google Cast ([SpacePlayCast]). */
internal object CastFlavor {
    fun controller(context: Context): CastController? = SpacePlayCast.get(context)
}
