package se.stadius.app

import android.app.SearchManager
import android.content.Context
import androidx.navigation.Navigation.findNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.navigation.NavController
import android.os.Bundle
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import android.content.Intent
import android.net.Uri
import android.view.Menu
import android.widget.SearchView
import androidx.appcompat.app.AppCompatActivity
import se.stadius.app.features.episode.EpisodeDetailsActivity
import se.stadius.app.features.nodes.OnNodeListFragmentInteractionListener
import se.stadius.app.features.show.ShowDetailsActivity
import se.stadius.app.models.Category
import se.stadius.app.models.Entity
import se.stadius.app.models.Show

class AstralMainActivity : AppCompatActivity(), OnNodeListFragmentInteractionListener {
    private var navView: BottomNavigationView? = null
    private var navController: NavController? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        navView = findViewById(R.id.nav_view)
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        val appBarConfiguration = AppBarConfiguration.Builder(
            R.id.navigation_home, R.id.navigation_categories, R.id.navigation_notifications
        )
            .build()
        navController = findNavController(this, R.id.nav_host_fragment)
        NavigationUI.setupActionBarWithNavController(this, navController!!, appBarConfiguration)
        NavigationUI.setupWithNavController(navView!!, navController!!)
        supportActionBar!!.hide()
        // Verify the action and get the query
        if (Intent.ACTION_SEARCH == intent.action) {
            intent.getStringExtra(SearchManager.QUERY)?.also { query ->

            }
        }
    }

    override fun onListFragmentInteraction(item: Entity?) {
        if (item is Category) {
            val bundle = Bundle()
            val uri = item.uri
            bundle.putString("category_id", uri)
            navController!!.navigate(R.id.navigation_shows, bundle)
        } else if (item is Show) {
            val i = Intent(this, ShowDetailsActivity::class.java)
            i.data = Uri.parse(item.uri)
            startActivity(i)
        }
    }
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the options menu from XML
        val inflater = menuInflater
        inflater.inflate(R.menu.options_menu, menu)

        // Get the SearchView and set the searchable configuration
        val searchManager = getSystemService(Context.SEARCH_SERVICE) as SearchManager
        (menu.findItem(R.id.menu_search).actionView as SearchView).apply {
            // Assumes current activity is the searchable activity
            setSearchableInfo(searchManager.getSearchableInfo(componentName))
            isIconifiedByDefault = false // Do not iconify the widget; expand it by default
        }

        return true
    }
}