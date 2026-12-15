package se.stadius.app.cast

import android.view.Menu
import com.google.android.gms.cast.framework.CastButtonFactory
import com.google.android.gms.cast.framework.media.widget.ExpandedControllerActivity
import se.stadius.app.R

/**
 * The full screen controller for what plays on the TV (the Cast SDK's own): cover, title, seek bar,
 * play/pause, ±30 s and the Cast button to stop casting. Opened from the mini controller, the media
 * notification and the lock screen.
 */
class ExpandedControlsActivity : ExpandedControllerActivity() {
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        menuInflater.inflate(R.menu.cast_expanded_controller, menu)
        CastButtonFactory.setUpMediaRouteButton(this, menu, R.id.media_route_menu_item)
        return true
    }
}
