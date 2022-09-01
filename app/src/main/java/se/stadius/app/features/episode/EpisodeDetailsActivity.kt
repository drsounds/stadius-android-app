package se.stadius.app.features.episode

import se.stadius.app.AstralApplication
import android.widget.TextView
import se.stadius.app.views.WebImageView
import se.stadius.app.adapters.ResourcesArrayAdapter
import android.widget.ImageButton
import android.os.Bundle
import se.stadius.app.R
import androidx.core.text.HtmlCompat
import android.widget.AdapterView.OnItemClickListener
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import io.reactivex.rxjava3.core.MaybeObserver
import io.reactivex.rxjava3.disposables.Disposable
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.episodeDetailsViewModel
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.models.Episode
import se.stadius.app.models.Node

class EpisodeDetailsActivity : AppCompatActivity() {
    private var application: AstralApplication? = null
    var model: EpisodeDetailsViewModel = EpisodeDetailsViewModel()
    var episode: Episode? = null
        private set
    private var tvName: TextView? = null
    private var tvDescription: TextView? = null
    private var tvContextName: TextView? = null
    private var vwImage: WebImageView? = null
    private var adapter: ResourcesArrayAdapter? = null
    private var listView: ListView? = null
    private var tvRights: TextView? = null
    private var playButton: ImageButton? = null
    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_episode)
        application = applicationContext as AstralApplication
        tvName = findViewById<View>(R.id.name) as TextView
        tvContextName = findViewById<View>(R.id.context_name) as TextView
        vwImage = findViewById<View>(R.id.image) as WebImageView
        tvDescription = findViewById<View>(R.id.description) as TextView
        listView = findViewById<View>(R.id.list_view) as ListView
        tvRights = findViewById<View>(R.id.rights) as TextView
        playButton = findViewById<View>(R.id.play_button) as ImageButton
        episodeDetailsViewModel.episode.observe(this) {
            episode ->
            if (episode != null) {
                setEpisode(episode)
            }
        }
        if (intent.data != null) {
            episodeDetailsViewModel.loadEpisodeById(intent.data.toString(), true, this)
        }
    }

    fun setEpisode(episode: Episode) {
        this.episode = episode
        adapter = ResourcesArrayAdapter(this, 0)
        val show = episode.season!!.show
        val name = episode.name
        tvContextName!!.text = show!!.name
        tvName!!.text = episode.name
        tvDescription!!.text = episode.description
        tvRights!!.text = HtmlCompat.fromHtml(
            resources.getString(R.string.sample_rights),
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )
        for (s in show.seasons) {
            adapter!!.add(s)
            for (e in s.episodes) {
                adapter!!.add(e)
            }
        }
        listView!!.adapter = adapter
        AstralApplication.setListViewHeightBasedOnChildren(listView!!)
        val imageUrl = episode.imageUrl
        vwImage!!.src = imageUrl
        listView!!.onItemClickListener = OnItemClickListener { parent, view, position, id ->
            val r = parent.getItemAtPosition(position) as Node
            val i = Intent(this@EpisodeDetailsActivity, EpisodeDetailsActivity::class.java)
            i.data = Uri.parse(r.url)
            startActivity(i)
        }
        playButton!!.setOnClickListener {
            val mediaUri = Uri.parse("stadius:enclosure:" + episode.enclosure!!.id)
            if (mediaUri != null) {
                val i = Intent(this@EpisodeDetailsActivity, VideoPlayerActivity::class.java)
                i.data = mediaUri
                startActivity(i)
            }
        }
        vwImage!!.setOnClickListener {
            val mediaUri = Uri.parse("stadius:enclosure:" + episode.enclosure!!.id)
            if (mediaUri != null) {
                val i = Intent(this@EpisodeDetailsActivity, VideoPlayerActivity::class.java)
                i.data = mediaUri
                startActivity(i)
            }
        }
    }
}