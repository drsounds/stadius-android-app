package se.stadius.app.utils

import android.content.Context
import se.stadius.app.R
import se.stadius.app.models.Node
import se.stadius.app.models.PlayableCreativeNode
import java.text.DateFormat
import java.util.Date

/** A date and time in the device's locale and time zone, short. */
fun formatDateTime(date: Date): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(date)

/**
 * "Upcoming · <when it's published>" or "Expired" for an episode or video
 * outside its publish window (see PlayableCreativeNode.availability), else null.
 */
fun availabilityLabel(context: Context, node: Node?): String? {
    val playable = node as? PlayableCreativeNode ?: return null
    return when {
        playable.isUpcoming -> playable.availableFrom
            ?.let { context.getString(R.string.availability_upcoming_at, formatDateTime(it)) }
            ?: context.getString(R.string.availability_upcoming)
        playable.isExpired -> context.getString(R.string.availability_expired)
        else -> null
    }
}
