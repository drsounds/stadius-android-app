package se.stadius.app.adapters

import android.content.Context
import se.stadius.app.models.Node.name
import se.stadius.app.models.Node.imageUrl
import android.widget.ArrayAdapter
import android.view.ViewGroup
import android.view.LayoutInflater
import android.view.View
import se.stadius.app.R
import android.widget.TextView
import se.stadius.app.models.*
import se.stadius.app.views.WebImageView
import java.lang.Exception
import java.util.*

class ResourcesArrayAdapter(context: Context, resource: Int) :
    ArrayAdapter<Node?>(context, resource) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        var convertView = convertView
        val r = getItem(position)
        if (r is Category) {
            val category = r
            convertView =
                LayoutInflater.from(context).inflate(R.layout.item_resource, parent, false)
            (convertView.findViewById<View>(R.id.name) as TextView).text =
                Objects.requireNonNull(category).name
            //            ((TextView) convertView.findViewById(R.id.description)).setText(Objects.requireNonNull(category).getDescription());
            try {
                (convertView.findViewById<View>(R.id.image) as WebImageView).src =
                    Objects.requireNonNull(category).getImages().get(0).getUrl()
            } catch (e: Exception) {
            }
        }
        if (r is Show) {
            val show = r
            convertView =
                LayoutInflater.from(context).inflate(R.layout.item_resource, parent, false)
            (convertView.findViewById<View>(R.id.name) as TextView).text =
                Objects.requireNonNull(show).name
            //            ((TextView) convertView.findViewById(R.id.description)).setText(Objects.requireNonNull(show).getDescription());
            try {
                (convertView.findViewById<View>(R.id.image) as WebImageView).src =
                    Objects.requireNonNull(show).getImages().get(0).getUrl()
            } catch (e: Exception) {
            }
        }
        if (r is Season) {
            val inflater = context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            convertView = inflater.inflate(R.layout.item_season, parent, false)
            val tvName = convertView.findViewById<View>(R.id.name) as TextView
            tvName.text = Objects.requireNonNull(r).name
        }
        if (r is Episode) {
            val episode = r
            convertView = LayoutInflater.from(context).inflate(R.layout.item_episode, parent, false)
            (convertView.findViewById<View>(R.id.name) as TextView).text =
                Objects.requireNonNull(episode).name
            //            ((TextView) convertView.findViewById(R.id.description)).setText(Objects.requireNonNull(episode).getDescription());
            try {
                (convertView.findViewById<View>(R.id.image_view) as WebImageView).src =
                    Objects.requireNonNull(episode).imageUrl
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return convertView!!
    }

    companion object {
        private const val VIEW_TYPE_EPISODE = 2
        private const val VIEW_TYPE_SEASON = 1
    }
}