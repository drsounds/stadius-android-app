package se.stadius.app.service.firestore

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * The Firebase identity [FirestorePlaylistStadiusService] scopes a user's
 * playlists under (users/{uid}/playlists/...), via Firestore security rules
 * keyed on `request.auth.uid`.
 *
 * There's no Stadius account system yet (see [se.stadius.app.service.StadiusService]'s
 * class doc - login()/register() are no-ops for the only registered
 * account-bearing service), so this signs in anonymously: Firebase mints a
 * stable uid for the install and keeps it signed in across restarts, with no
 * sign-in screen needed. That uid is a real Firebase Auth identity, so it
 * can be upgraded to a linked Google/email account later
 * (FirebaseAuth.currentUser.linkWithCredential) without losing the
 * playlists already written under it.
 */
object StadiusAuth {
    /** The signed-in uid, signing in anonymously first if there isn't one yet. */
    suspend fun uid(): String {
        val auth = FirebaseAuth.getInstance()
        auth.currentUser?.let { return it.uid }
        return suspendCancellableCoroutine { cont ->
            auth.signInAnonymously()
                .addOnSuccessListener { result ->
                    val user = result.user
                    if (user != null) cont.resume(user.uid)
                    else cont.resumeWithException(IllegalStateException("Anonymous sign-in returned no user"))
                }
                .addOnFailureListener { cont.resumeWithException(it) }
        }
    }
}
