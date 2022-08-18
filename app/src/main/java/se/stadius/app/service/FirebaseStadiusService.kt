package se.stadius.app.service
import com.google.firebase.Timestamp
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.firestoreSettings
import com.google.firebase.firestore.ktx.toObject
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

    override suspend fun generateAudiobook(name: String, description: String, text: String, language: String): Book? {
        TODO("Not yet implemented")
    }

    override fun getFavorites(q: String): MutableList<Favorite>? {
        TODO("Not yet implemented")
    }

    override fun getShow(id: String, refresh: Boolean): Show? {
        TODO("Not yet implemented")
    }

    override fun search(q: String, type: String?): MutableList<Node>? {
        TODO("Not yet implemented")
    }

    override fun getEpisode(id: String, refresh: Boolean): Episode? {
        TODO("Not yet implemented")
    }

    override fun toggleCreateFavorite(uri: String): Favorite? {
        TODO("Not yet implemented")
    }
}