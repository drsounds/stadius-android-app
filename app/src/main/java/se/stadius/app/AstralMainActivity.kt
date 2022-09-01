package se.stadius.app

import androidx.navigation.Navigation.findNavController
import se.stadius.app.features.shows.ShowsFragment
import se.stadius.app.features.categories.CategoriesFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.navigation.NavController
import android.os.Bundle
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import se.stadius.app.features.episode.EpisodeDetailsActivity
import se.stadius.app.features.show.ShowDetailsActivity
import se.stadius.app.models.Category
import se.stadius.app.models.Show

class AstralMainActivity : AppCompatActivity(), ShowsFragment.OnListFragmentInteractionListener,
    CategoriesFragment.OnListFragmentInteractionListener {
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
        NavigationUI.setupWithNavController(navView, navController!!)
        supportActionBar!!.hide()
        val i = Intent(this, EpisodeDetailsActivity::class.java)
        i.data = Uri.parse("https://astral.fm/episode/kOdv2Jhvk6UMjFGmgE1bAn")
        startActivity(i)
    }

    fun onListFragmentInteraction(item: Category) {
        val bundle = Bundle()
        val uri = item.uri
        bundle.putString("category_id", uri)
        navController!!.navigate(R.id.navigation_shows, bundle)
    }

    override fun onListFragmentInteraction(item: Show) {
        val i = Intent(this, ShowDetailsActivity::class.java)
        i.data = Uri.parse(item.uri)
        startActivity(i)
    }

    override fun onPointerCaptureChanged(hasCapture: Boolean) {
        super.onPointerCaptureChanged(hasCapture)
    }
}