package se.stadius.app.features.show

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.AstralApplication
import se.stadius.app.R
import se.stadius.app.adapters.ResourcesArrayAdapter
import se.stadius.app.features.episode.EpisodeDetailsActivity
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.models.Episode
import se.stadius.app.models.Node
import se.stadius.app.models.Show
import se.stadius.app.views.WebImageView
import java.lang.Exception

class ShowDetailsActivity : AppCompatActivity() {
    private var application: AstralApplication? = null
    private var model: ShowDetailsViewModel? = null
    var show: Show? = null
        private set
    private var tvName: TextView? = null
    private var tvDescription: TextView? = null
    private var vwImage: WebImageView? = null
    private var adapter: ResourcesArrayAdapter? = null
    private var listView: ListView? = null
    private var playButton: ImageButton? = null
    private var lastEpisode: Episode? = null
    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_show)
        model = ShowDetailsViewModel()
        model!!.show.observe(this) {
            show ->
            if (show != null) {
                setShow(show)
            }
        }
        application = applicationContext as AstralApplication
        tvName = findViewById<View>(R.id.name) as TextView
        vwImage = findViewById<View>(R.id.image) as WebImageView
        tvDescription = findViewById<View>(R.id.description) as TextView
        listView = findViewById<View>(R.id.list_view) as ListView
        playButton = findViewById<View>(R.id.play_button) as ImageButton
        if (intent.data != null) {
            val uri = intent.data
            GlobalScope.launch {
                model!!.loadShowById(uri.toString(), true, this@ShowDetailsActivity)
            }
        }
    }

    fun setShow(show: Show) {
        this.show = show
        adapter = ResourcesArrayAdapter(this, 0)
        try {
            lastEpisode = show.seasons[0].episodes[0]
        } catch (e: Exception) {
        }
        val name = show.name
        tvName!!.setText(name)
        tvDescription!!.setText(show.description)
        val imageUrl = show.imageUrl
        vwImage!!.src = (imageUrl)
        for (s in show.seasons) {
            adapter!!.add(s)
            for (e in s.episodes) {
                adapter!!.add(e)
            }
        }
        listView!!.adapter = adapter
        listView!!.setOnItemClickListener(object : AdapterView.OnItemClickListener {
            override fun onItemClick(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                val r: Node = parent.getItemAtPosition(position) as Node
                val i = Intent(this@ShowDetailsActivity, EpisodeDetailsActivity::class.java)
                i.setData(Uri.parse(r.url))
                startActivity(i)
            }
        })
        AstralApplication.setListViewHeightBasedOnChildren(listView!!)
        vwImage!!.setOnClickListener(View.OnClickListener {
            val mediaUri = Uri.parse(lastEpisode!!.uri)
            if (mediaUri != null) {
                val i = Intent(this@ShowDetailsActivity, VideoPlayerActivity::class.java)
                i.setData(mediaUri)
                startActivity(i)
            }
        })
        playButton!!.setOnClickListener(View.OnClickListener {
            val mediaUri = Uri.parse(lastEpisode!!.uri)
            if (mediaUri != null) {
                val i = Intent(this@ShowDetailsActivity, VideoPlayerActivity::class.java)
                i.setData(mediaUri)
                startActivity(i)
            }
        })
    }
}