package se.stadius.app.views

import android.content.Context
import com.bumptech.glide.Glide
import se.stadius.app.R
import android.content.res.TypedArray
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView

/**
 * Created by alecca on efter Kristus 2017-08-22.
 */
class WebImageView(context: Context, attrs: AttributeSet?) : AppCompatImageView(context, attrs) {
    private var mSrc: String? = null
    var src: String?
        get() = if (mSrc == null) "" else mSrc
        set(mSrc) {
            if (mSrc == null) return
            if (mSrc.length == 0) return
            this.mSrc = mSrc
            Glide.with(context)
                .load(mSrc)
                .centerCrop()
                .placeholder(R.drawable.image_placeholder)
                .into(this)
        }

    init {
        val a = context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.WebImageView,
            0, 0
        )
        src = try {
            a.getString(R.styleable.WebImageView_src)
        } finally {
            a.recycle()
        }
    }
}