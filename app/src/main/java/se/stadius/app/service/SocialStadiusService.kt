package se.stadius.app.service

/**
 * Social media integrations: people and sharing. For future
 * implementations - no registered service provides it yet, so callers must
 * handle [StadiusServices.social] returning null.
 */
interface SocialStadiusService : StadiusService {
    suspend fun getUser(id: String): User?

    /** People following the node (show, episode, playlist...) at [uri]. */
    suspend fun getFollowers(uri: String): List<User>

    /** Shares the node at [uri], returning whether it was posted. */
    suspend fun share(uri: String, message: String): Boolean
}
