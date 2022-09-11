package se.stadius.app.features.nodes

import android.app.Activity
import android.content.Context
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import se.stadius.app.R
import se.stadius.app.models.Entity
import se.stadius.app.views.WebImageView

/**
 * [RecyclerView.Adapter] that can display a [Show] and makes a call to the
 * specified [OnListFragmentInteractionListener].
 * TODO: Replace the implementation with code for your data type.
 */
class NodeRecyclerViewAdapter(
    items: List<Entity>,
    listener: OnNodeListFragmentInteractionListener?,
    context: Context
) :
    RecyclerView.Adapter<NodeRecyclerViewAdapter.ViewHolder>() {
    private val mValues: List<Entity>
    private val mListener: OnNodeListFragmentInteractionListener?
    private val mContext: Context
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view: View = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_resource_vertical, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.mItem = mValues[position]
        holder.mNameView.setText(holder.mItem!!.name)
        holder.mDescriptionView.setText(holder.mItem!!.description)
        holder.mImageView.src = holder.mItem!!.imageUrl
        val display = (mContext as Activity).windowManager.defaultDisplay
        val displaymetrics = DisplayMetrics()
        display.getMetrics(displaymetrics)

        //holder.mImageView.setLayoutParams(new LinearLayout.LayoutParams(holder.mView.getWidth(), (int)(holder.mView.getWidth() * 0.8)));
        holder.mView.setOnClickListener {
            if (null != mListener) {
                // Notify the active callbacks interface (the activity, if the
                // fragment is attached to one) that an item has been selected.
                mListener.onListFragmentInteraction(holder.mItem)
            }
        }
    }

    override fun getItemCount(): Int {
        return mValues.size
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mView: View
        val mImageView: WebImageView
        val mNameView: TextView
        val mDescriptionView: TextView
        var mItem: Entity? = null
        override fun toString(): String {
            return super.toString() + " '"
        }

        init {
            mView = view
            mImageView = view.findViewById<View>(R.id.image_view) as WebImageView
            mNameView = view.findViewById<View>(R.id.name) as TextView
            mDescriptionView = view.findViewById<View>(R.id.description) as TextView
        }
    }

    init {
        mValues = items
        mListener = listener
        mContext = context
    }
}