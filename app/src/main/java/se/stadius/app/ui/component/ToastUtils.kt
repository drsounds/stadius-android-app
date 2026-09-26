package se.stadius.app.ui.component

import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

/**
 * A toast with an indeterminate spinner, for an update that already shows its
 * result underneath (the playlist view, refreshed in place) rather than a
 * full-screen loading state - see PlaylistViewModel's update methods. Call
 * [Toast.cancel] on the returned instance once the operation finishes, rather
 * than waiting out its default duration.
 */
@Suppress("DEPRECATION")
fun showLoadingToast(context: Context, message: String): Toast {
    val progressBar = ProgressBar(context).apply {
        isIndeterminate = true
    }
    val label = TextView(context).apply {
        text = message
        setPadding(24, 0, 0, 0)
    }
    val layout = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(32, 24, 32, 24)
        addView(progressBar)
        addView(label)
    }
    return Toast(context).apply {
        duration = Toast.LENGTH_LONG
        view = layout
        show()
    }
}

fun showResultToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
