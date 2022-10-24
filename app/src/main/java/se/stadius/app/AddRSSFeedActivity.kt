package se.stadius.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import kotlinx.coroutines.*
import se.stadius.app.databinding.ActivityAddRssfeedBinding

class AddRSSFeedActivity : AppCompatActivity() {

    private val scope = CoroutineScope(newSingleThreadContext("name"))
    var addRSSFeedButton : Button? = null
    var rssFeedEditText : EditText? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_rssfeed)
        if (intent.data != null) {
            rssFeedEditText!!.setText(intent.data!!.toString())
        }
        addRSSFeedButton = findViewById(R.id.button_add_rss_feed)
        rssFeedEditText = findViewById(R.id.edittext_rss_feed)
        addRSSFeedButton!!.setOnClickListener {
            val url = rssFeedEditText!!.text.toString()
            val service = createStadiusService(this)
            scope.launch {
                val show = service.registerShowFeed(url)
                GlobalScope.launch(Dispatchers.Main) {
                    if (show != null) {
                        addRSSFeedButton!!.setText(R.string.show_added_successfully)
                    }
                    Toast.makeText(this@AddRSSFeedActivity, "Added show '" + show!!.name + "' with URL '" + show.rssFeedUrl + "'", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

}