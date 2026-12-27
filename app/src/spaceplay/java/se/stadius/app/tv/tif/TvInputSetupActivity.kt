package se.stadius.app.tv.tif

import android.app.Activity
import android.graphics.Color
import android.media.tv.TvInputInfo
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import se.stadius.app.R
import java.io.IOException

/**
 * The live channels app's setup for Space Play's TV input ([SpacePlayTvInputService]): adds every
 * public channel with its programmes to the TV's guide ([EpgSync]), starts the hourly guide sync
 * and hands back to the live channels app. Nothing to choose: the channels are Spacify's public
 * ones, the same as on the Channels tab.
 */
class TvInputSetupActivity : ComponentActivity() {
    private companion object {
        const val TAG = "SpacePlayTifSetup"
    }

    private lateinit var status: TextView
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (48 * resources.displayMetrics.density).toInt()
        progress = ProgressBar(this)
        status = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            gravity = Gravity.CENTER
            setText(R.string.tif_setup_syncing)
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(pad, pad, pad, pad)
            addView(TextView(this@TvInputSetupActivity).apply {
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 32f)
                gravity = Gravity.CENTER
                setText(R.string.tif_setup_title)
            })
            addView(progress, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = pad / 2
                bottomMargin = pad / 2
            })
            addView(status)
        })
        if (savedInstanceState == null) run()
    }

    private fun run() {
        lifecycleScope.launch {
            val count = try {
                EpgSync.sync(this@TvInputSetupActivity)
            } catch (e: Exception) {
                Log.w(TAG, "Channel setup failed", e)
                progress.visibility = android.view.View.GONE
                // Only a failed fetch is about the connection; anything else (the TV provider
                // refusing a write, ...) says so, with the error, instead of blaming the network.
                status.text = if (e is IOException) getString(R.string.tif_setup_failed)
                else getString(R.string.tif_setup_error, e.message ?: e.javaClass.simpleName)
                setResult(Activity.RESULT_CANCELED)
                return@launch
            }
            EpgSyncJobService.schedule(this@TvInputSetupActivity)
            progress.visibility = android.view.View.GONE
            status.text = if (count == 0) getString(R.string.tif_setup_none)
            else resources.getQuantityString(R.plurals.tif_setup_done, count, count)
            setResult(Activity.RESULT_OK, intent?.getStringExtra(TvInputInfo.EXTRA_INPUT_ID)?.let {
                android.content.Intent().putExtra(TvInputInfo.EXTRA_INPUT_ID, it)
            })
            // Long enough to read, then back to the live channels app.
            delay(2000)
            finish()
        }
    }
}
