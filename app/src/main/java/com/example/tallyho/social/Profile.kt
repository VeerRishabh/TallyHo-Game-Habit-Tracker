package com.example.tallyho.social

import kotlin.random.Random

/** What a friend can see about you. Habit names and history never leave the device. */
data class Profile(
    val uid: String,
    val displayName: String,
    val friendCode: String,
    val xp: Int = 0,
    val level: Int = 1,
    val bestStreak: Int = 0
)

data class RankedProfile(val rank: Int, val profile: Profile, val isMe: Boolean)

sealed interface AddFriendResult {
    data class Added(val friend: Profile) : AddFriendResult
    object InvalidCode : AddFriendResult
    object Self : AddFriendResult
    object NotFound : AddFriendResult
    object AlreadyFriends : AddFriendResult
    object LimitReached : AddFriendResult
}

/** 6-character codes without look-alike characters (no 0/O, 1/I). */
object FriendCode {
    const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    const val LENGTH = 6

    fun generate(random: Random = Random.Default): String =
        (1..LENGTH).map { ALPHABET[random.nextInt(ALPHABET.length)] }.joinToString("")

    fun normalize(raw: String): String = raw.trim().uppercase().replace(" ", "").replace("-", "")

    fun isValid(code: String): Boolean = code.length == LENGTH && code.all { it in ALPHABET }
}

object Leaderboard {
    /** Highest XP first; ties broken by best streak, then name. Equal XP and streak share a rank (1, 2, 2, 4...). */
    fun rank(me: Profile, friends: List<Profile>): List<RankedProfile> {
        val everyone = (friends.filter { it.uid != me.uid } + me).sortedWith(
            compareByDescending<Profile> { it.xp }
                .thenByDescending { it.bestStreak }
                .thenBy { it.displayName.lowercase() }
        )
        var rank = 0
        var prevXp = -1
        var prevStreak = -1
        return everyone.mapIndexed { index, p ->
            if (p.xp != prevXp || p.bestStreak != prevStreak) rank = index + 1
            prevXp = p.xp
            prevStreak = p.bestStreak
            RankedProfile(rank, p, p.uid == me.uid)
        }
    }
}
