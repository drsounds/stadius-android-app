package se.stadius.app.features.categories;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import se.stadius.app.core.models.Category;
import se.stadius.app.play.R;
import se.stadius.app.play.ui.categories.CategoriesFragment.OnListFragmentInteractionListener;
import se.stadius.app.views.WebImageView;

/**
 * {@link RecyclerView.Adapter} that can display a {@link Category} and makes a call to the
 * specified {@link OnListFragmentInteractionListener}.
 * TODO: Replace the implementation with code for your data type.
 */
public class CategoryRecyclerViewAdapter extends RecyclerView.Adapter<CategoryRecyclerViewAdapter.ViewHolder> {

    private final List<Category> mValues;
    private final OnListFragmentInteractionListener mListener;
    private final Context mContext;

    public CategoryRecyclerViewAdapter(List<Category> items, OnListFragmentInteractionListener listener, Context context) {
        mValues = items;
        mListener = listener;
        mContext = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        holder.mItem = mValues.get(position);
        holder.mImageView.setSrc(holder.mItem.getImageUrl());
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
        public final LinearLayout mView;
        public final ConstraintLayout mConstraintView;
        public final WebImageView mImageView;
        public Category mItem;

        public ViewHolder(View view) {
            super(view);
            mView = (LinearLayout)view;
            mConstraintView = (ConstraintLayout)((LinearLayout) view).getChildAt(0);
            mImageView = (WebImageView)view.findViewById(R.id.image_view);

        }

        @Override
        public String toString() {
            return super.toString() + " '";
        }
    }
}
