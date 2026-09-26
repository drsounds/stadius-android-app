package se.stadius.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import se.stadius.app.service.StadiusServices
import se.stadius.app.service.registerShowFeedWithAnyService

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
            scope.launch {
                val result = StadiusServices.registerShowFeedWithAnyService(this@AddRSSFeedActivity, url)
                GlobalScope.launch(Dispatchers.Main) {
                    if (result != null) {
                        val (show, _) = result
                        addRSSFeedButton!!.setText(R.string.show_added_successfully)
                        Toast.makeText(this@AddRSSFeedActivity, "Added show '" + show.name + "' with URL '" + show.rssFeedUrl + "'", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@AddRSSFeedActivity, "Couldn't add that feed", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

}