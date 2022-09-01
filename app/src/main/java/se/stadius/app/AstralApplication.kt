package se.stadius.app

import android.app.Application
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import android.widget.RelativeLayout
import com.google.android.exoplayer2.database.ExoDatabaseProvider
import com.google.android.exoplayer2.upstream.cache.NoOpCacheEvictor
import com.google.android.exoplayer2.upstream.cache.SimpleCache
import com.google.android.exoplayer2.util.Util
import java.io.File

class AstralApplication : Application() {
    private var userAgent: String? = null
    private var databaseProvider: ExoDatabaseProvider? = null
        private get() {
            if (field == null) {
                field = ExoDatabaseProvider(this)
            }
            return field
        }
    private var downloadDirectory: File? = null
        private get() {
            if (field == null) {
                field = getExternalFilesDir(null)
                if (field == null) {
                    field = filesDir
                }
            }
            return field
        }

    @get:Synchronized
    protected var downloadCache: SimpleCache? = null
        protected get() {
            if (field == null) {
                val downloadContentDirectory = File(downloadDirectory, DOWNLOAD_CONTENT_DIRECTORY)
                field = SimpleCache(downloadContentDirectory, NoOpCacheEvictor(), databaseProvider)
            }
            return field
        }
        private set

    override fun onCreate() {
        super.onCreate()
        userAgent = Util.getUserAgent(this, "ExoPlayerDemo")
    }

    companion object {
        private const val DOWNLOAD_CONTENT_DIRECTORY = "downloads"
        fun setListViewHeightBasedOnChildren(listView: ListView) {
            val listAdapter = listView.adapter
                ?: // pre-condition
                return
            var totalHeight = listView.paddingTop + listView.paddingBottom
            val desiredWidth =
                View.MeasureSpec.makeMeasureSpec(listView.width, View.MeasureSpec.AT_MOST)
            for (i in 0 until listAdapter.count) {
                val listItem = listAdapter.getView(i, null, listView)
                if (listItem != null) {
                    // This next line is needed before you call measure or else you won't get measured height at all. The listitem needs to be drawn first to know the height.
                    listItem.layoutParams = RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.WRAP_CONTENT,
                        RelativeLayout.LayoutParams.WRAP_CONTENT
                    )
                    listItem.measure(desiredWidth, View.MeasureSpec.UNSPECIFIED)
                    totalHeight += listItem.measuredHeight
                }
            }
            val params: ViewGroup.LayoutParams = listView.layoutParams
            params.height = totalHeight + listView.dividerHeight * (listAdapter.count - 1)
            listView.layoutParams = params
            listView.requestLayout()
        }
    }
}