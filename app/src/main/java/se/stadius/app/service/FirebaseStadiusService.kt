package se.stadius.app.service
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

import se.stadius.app.models.*

class FirebaseStadiusService : StadiusService() {
    val db = Firebase.firestore

    override fun getHub(id: String): CanvasObject? {
        TODO("Not yet implemented")
    }

    override fun login(username : String, password: String) : User? {
        TODO("Not yet implemented")
    }

    override fun getFavorites(q: String): MutableList<Favorite>? {
        TODO("Not yet implemented")
    }

    override fun getShow(id: String, refresh: Boolean): Show? {
        TODO("Not yet implemented")
    }

    override fun search(q: String, type: String?): MutableList<Entity>? {
        TODO("Not yet implemented")
    }

    override fun getEpisode(id: String, refresh: Boolean): Episode? {
        TODO("Not yet implemented")
    }

    override fun toggleCreateFavorite(uri: String): Favorite? {
        TODO("Not yet implemented")
    }
}