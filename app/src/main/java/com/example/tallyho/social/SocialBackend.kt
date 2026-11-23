package com.example.tallyho.social

/**
 * Everything the app needs from a server. Keeping it as an interface means the logic in
 * [SocialRepository] can be unit tested with a fake, and the backend could be swapped later.
 */
interface SocialBackend {
    /** Signs in anonymously (no email/password) and returns the user id. */
    suspend fun signIn(): String
    suspend fun saveProfile(profile: Profile)
    suspend fun findByCode(code: String): Profile?
    suspend fun friendUids(uid: String): List<String>
    suspend fun addFriend(uid: String, friendUid: String)
    suspend fun removeFriend(uid: String, friendUid: String)
    suspend fun profiles(uids: List<String>): List<Profile>
    /** Deletes the user's profile and friend list from the server. */
    suspend fun deleteProfile(uid: String)
}
