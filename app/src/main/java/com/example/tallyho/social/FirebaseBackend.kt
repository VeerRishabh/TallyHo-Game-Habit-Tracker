package com.example.tallyho.social

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/**
 * Firebase implementation. Data layout in Cloud Firestore:
 *   users/{uid}                -> displayName, friendCode, xp, level, bestStreak, updatedAt
 *   users/{uid}/friends/{fuid} -> addedAt
 * Fields are created lazily so nothing touches Firebase until the user opens the Friends tab and joins.
 */
class FirebaseBackend : SocialBackend {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val users get() = db.collection("users")

    override suspend fun signIn(): String {
        auth.currentUser?.let { return it.uid }
        return auth.signInAnonymously().await().user?.uid ?: error("Anonymous sign-in failed")
    }

    override suspend fun saveProfile(profile: Profile) {
        users.document(profile.uid).set(
            mapOf(
                "displayName" to profile.displayName,
                "friendCode" to profile.friendCode,
                "xp" to profile.xp,
                "level" to profile.level,
                "bestStreak" to profile.bestStreak,
                "updatedAt" to System.currentTimeMillis()
            ),
            SetOptions.merge()
        ).await()
    }

    override suspend fun findByCode(code: String): Profile? =
        users.whereEqualTo("friendCode", code).limit(1).get().await()
            .documents.firstOrNull()?.toProfile()

    override suspend fun friendUids(uid: String): List<String> =
        users.document(uid).collection("friends").get().await().documents.map { it.id }

    override suspend fun addFriend(uid: String, friendUid: String) {
        users.document(uid).collection("friends").document(friendUid)
            .set(mapOf("addedAt" to System.currentTimeMillis())).await()
    }

    override suspend fun removeFriend(uid: String, friendUid: String) {
        users.document(uid).collection("friends").document(friendUid).delete().await()
    }

    // Firestore's "in" queries accept at most 10 values, so fetch in chunks of 10.
    override suspend fun profiles(uids: List<String>): List<Profile> =
        uids.chunked(10).flatMap { chunk ->
            users.whereIn(FieldPath.documentId(), chunk).get().await().documents.mapNotNull { it.toProfile() }
        }

    override suspend fun deleteProfile(uid: String) {
        friendUids(uid).forEach { removeFriend(uid, it) }
        users.document(uid).delete().await()
    }

    private fun DocumentSnapshot.toProfile(): Profile? {
        val name = getString("displayName") ?: return null
        return Profile(
            uid = id,
            displayName = name,
            friendCode = getString("friendCode") ?: "",
            xp = (getLong("xp") ?: 0L).toInt(),
            level = (getLong("level") ?: 1L).toInt(),
            bestStreak = (getLong("bestStreak") ?: 0L).toInt()
        )
    }
}
