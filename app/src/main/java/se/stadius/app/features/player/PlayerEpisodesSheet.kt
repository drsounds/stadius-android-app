package se.stadius.app.features.player

import android.app.Activity
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.squareup.picasso.Picasso
import se.stadius.app.R
import se.stadius.app.models.Episode

/** A row of the video player's "More episodes" / "Discover more" sheets. */
sealed class PlayerSheetEntry {
    /** A season heading, or a link ("Go to <show>") when [onClick] is set. */
    data class Header(val text: String, val onClick: (() -> Unit)? = null) : PlayerSheetEntry()

    data class Item(val episode: Episode, val detail: String, val isCurrent: Boolean) : PlayerSheetEntry()
}

/**
 * Shows [entries] in a dark bottom sheet over the player; picking an episode
 * closes the sheet and calls [onEpisode]. Scrolls to the playing episode.
 */
fun showPlayerEpisodesSheet(
    activity: Activity,
    title: String,
    entries: List<PlayerSheetEntry>,
    onEpisode: (Episode) -> Unit,
): BottomSheetDialog {
    val dialog = BottomSheetDialog(activity, com.google.android.material.R.style.Theme_Design_BottomSheetDialog)
    val content = LayoutInflater.from(activity).inflate(R.layout.sheet_player_episodes, null)
    content.findViewById<TextView>(R.id.sheet_title).text = title
    content.findViewById<View>(R.id.sheet_empty).visibility =
        if (entries.none { it is PlayerSheetEntry.Item }) View.VISIBLE else View.GONE
    val list = content.findViewById<RecyclerView>(R.id.sheet_list)
    list.layoutManager = LinearLayoutManager(activity)
    list.adapter = PlayerSheetAdapter(entries) { entry ->
        when (entry) {
            is PlayerSheetEntry.Item -> {
                dialog.dismiss()
                if (!entry.isCurrent) onEpisode(entry.episode)
            }
            is PlayerSheetEntry.Header -> entry.onClick?.let {
                dialog.dismiss()
                it()
            }
        }
    }
    val current = entries.indexOfFirst { it is PlayerSheetEntry.Item && it.isCurrent }
    if (current > 0) list.scrollToPosition(current)
    dialog.setContentView(content)
    // The sheet's own background would show square corners around ours.
    dialog.setOnShowListener {
        dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)?.let { sheet ->
            sheet.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            BottomSheetBehavior.from(sheet).apply {
                // Half the screen at first (more on a phone on its side), drag up for the rest.
                peekHeight = (activity.resources.displayMetrics.heightPixels * 0.6).toInt()
                skipCollapsed = false
            }
        }
    }
    dialog.show()
    return dialog
}

private class PlayerSheetAdapter(
    private val entries: List<PlayerSheetEntry>,
    private val onClick: (PlayerSheetEntry) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    override fun getItemViewType(position: Int): Int =
        if (entries[position] is PlayerSheetEntry.Header) TYPE_HEADER else TYPE_ITEM

    override fun getItemCount(): Int = entries.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val layout = if (viewType == TYPE_HEADER) R.layout.item_player_sheet_header else R.layout.item_player_episode
        return object : RecyclerView.ViewHolder(inflater.inflate(layout, parent, false)) {}
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val view = holder.itemView
        when (val entry = entries[position]) {
            is PlayerSheetEntry.Header -> {
                (view as TextView).text = entry.text
                view.isClickable = entry.onClick != null
                view.setOnClickListener(if (entry.onClick != null) View.OnClickListener { onClick(entry) } else null)
            }
            is PlayerSheetEntry.Item -> {
                view.findViewById<TextView>(R.id.episode_title).text = entry.episode.name
                view.findViewById<TextView>(R.id.episode_detail).text = entry.detail
                view.background = if (entry.isCurrent) {
                    view.context.getDrawable(R.drawable.player_queue_current)
                } else {
                    val ripple = TypedValue()
                    view.context.theme.resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)
                    view.context.getDrawable(ripple.resourceId)
                }
                val image = view.findViewById<ImageView>(R.id.episode_image)
                val url = entry.episode.imageUrl.takeIf { it.startsWith("http") && !it.contains("via.placeholder.com") }
                if (url != null) {
                    Picasso.get().load(url).fit().centerCrop().into(image)
                } else {
                    Picasso.get().cancelRequest(image)
                    image.setImageDrawable(null)
                }
                view.setOnClickListener { onClick(entry) }
            }
        }
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }
}
