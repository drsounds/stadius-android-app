package se.stadius.app.features.shows;

import android.app.Activity;
import android.content.Context;
import android.graphics.Point;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import se.stadius.app.core.models.Show;
import se.stadius.app.play.R;
import se.stadius.app.play.ui.shows.ShowsFragment.OnListFragmentInteractionListener;
import se.stadius.app.views.WebImageView;

/**
 * {@link RecyclerView.Adapter} that can display a {@link Show} and makes a call to the
 * specified {@link OnListFragmentInteractionListener}.
 * TODO: Replace the implementation with code for your data type.
 */
public class ShowRecyclerViewAdapter extends RecyclerView.Adapter<ShowRecyclerViewAdapter.ViewHolder> {

    private final List<Show> mValues;
    private final OnListFragmentInteractionListener mListener;
    private final Context mContext;

    public ShowRecyclerViewAdapter(List<Show> items, OnListFragmentInteractionListener listener, Context context) {
        mValues = items;
        mListener = listener;
        mContext = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_resource_vertical, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        holder.mItem = mValues.get(position);
        holder.mNameView.setText(holder.mItem.getName());
        holder.mDescriptionView.setText(holder.mItem.getDescription());
        holder.mImageView.setSrc(holder.mItem.getImageUrl());
        Display display = ((Activity)mContext).getWindowManager().getDefaultDisplay();
        DisplayMetrics displaymetrics = new DisplayMetrics();
        display.getMetrics(displaymetrics);

        //holder.mImageView.setLayoutParams(new LinearLayout.LayoutParams(holder.mView.getWidth(), (int)(holder.mView.getWidth() * 0.8)));
        holder.mView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != mListener) {
                    // Notify the active callbacks interface (the activity, if the
                    // fragment is attached to one) that an item has been selected.
                    mListener.onListFragmentInteraction(holder.mItem);
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return mValues.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public final View mView;
        public final WebImageView mImageView;
        public final TextView mNameView;
        public final TextView mDescriptionView;
        public Show mItem;

        public ViewHolder(View view) {
            super(view);
            mView = (View)view;
            mImageView = (WebImageView)view.findViewById(R.id.image_view);
            mNameView = (TextView)view.findViewById(R.id.name);
            mDescriptionView = (TextView)view.findViewById(R.id.description);
        }

        @Override
        public String toString() {
            return super.toString() + " '";
        }
    }
}
