package com.example.tallyho.social

import kotlin.random.Random

/** Friend/leaderboard rules. No Firebase code here, so it is fully unit-testable. */
class SocialRepository(
    private val backend: SocialBackend,
    private val random: Random = Random.Default
) {
    /** Signs in, makes (or reuses) a friend code and publishes the profile. */
    suspend fun join(displayName: String, existingCode: String?, xp: Int, level: Int, bestStreak: Int): Profile {
        val uid = backend.signIn()
        val code = existingCode ?: uniqueCode()
        val profile = Profile(uid, displayName.trim(), code, xp, level, bestStreak)
        backend.saveProfile(profile)
        return profile
    }

    suspend fun pushStats(me: Profile, xp: Int, level: Int, bestStreak: Int): Profile {
        val updated = me.copy(xp = xp, level = level, bestStreak = bestStreak)
        backend.saveProfile(updated)
        return updated
    }

    suspend fun addFriendByCode(me: Profile, rawCode: String): AddFriendResult {
        val code = FriendCode.normalize(rawCode)
        if (!FriendCode.isValid(code)) return AddFriendResult.InvalidCode
        if (code == me.friendCode) return AddFriendResult.Self

        val friend = backend.findByCode(code) ?: return AddFriendResult.NotFound
        if (friend.uid == me.uid) return AddFriendResult.Self

        val existing = backend.friendUids(me.uid)
        if (friend.uid in existing) return AddFriendResult.AlreadyFriends
        if (existing.size >= MAX_FRIENDS) return AddFriendResult.LimitReached

        backend.addFriend(me.uid, friend.uid)
        return AddFriendResult.Added(friend)
    }

    suspend fun removeFriend(me: Profile, friendUid: String) = backend.removeFriend(me.uid, friendUid)

    suspend fun leaderboard(me: Profile): List<RankedProfile> {
        val friends = backend.profiles(backend.friendUids(me.uid))
        return Leaderboard.rank(me, friends)
    }

    suspend fun leave(me: Profile) = backend.deleteProfile(me.uid)

    private suspend fun uniqueCode(): String {
        repeat(5) {
            val candidate = FriendCode.generate(random)
            if (backend.findByCode(candidate) == null) return candidate
        }
        error("Couldn't generate a unique friend code")
    }

    companion object { const val MAX_FRIENDS = 10 }
}
