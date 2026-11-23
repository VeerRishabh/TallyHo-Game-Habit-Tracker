package com.example.tallyho.social

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** In-memory stand-in for Firebase. */
class FakeSocialBackend : SocialBackend {
    val profiles = mutableMapOf<String, Profile>()
    val friends = mutableMapOf<String, MutableSet<String>>()
    var currentUid = "me"

    override suspend fun signIn() = currentUid
    override suspend fun saveProfile(profile: Profile) { profiles[profile.uid] = profile }
    override suspend fun findByCode(code: String) = profiles.values.firstOrNull { it.friendCode == code }
    override suspend fun friendUids(uid: String) = friends[uid]?.toList() ?: emptyList()
    override suspend fun addFriend(uid: String, friendUid: String) { friends.getOrPut(uid) { mutableSetOf() }.add(friendUid) }
    override suspend fun removeFriend(uid: String, friendUid: String) { friends[uid]?.remove(friendUid) }
    override suspend fun profiles(uids: List<String>) = uids.mapNotNull { profiles[it] }
    override suspend fun deleteProfile(uid: String) { profiles.remove(uid); friends.remove(uid) }
}

class FriendCodeTest {
    @Test fun generatedCodesAreValid() {
        repeat(50) { assertTrue(FriendCode.isValid(FriendCode.generate())) }
    }

    @Test fun normalizeCleansInput() {
        assertEquals("ABC234", FriendCode.normalize(" abc-23 4 "))
    }

    @Test fun lookAlikeCharactersAreInvalid() {
        assertFalse(FriendCode.isValid("ABC0EF")) // zero
        assertFalse(FriendCode.isValid("ABCIEF")) // letter I
        assertFalse(FriendCode.isValid("ABC12"))  // too short
    }
}

class LeaderboardTest {
    private fun p(uid: String, name: String, xp: Int, streak: Int = 0) = Profile(uid, name, "CODE$uid", xp, 1, streak)

    @Test fun ordersByXpDescending() {
        val board = Leaderboard.rank(p("me", "Me", 100), listOf(p("a", "Ann", 300), p("b", "Bo", 50)))
        assertEquals(listOf("Ann", "Me", "Bo"), board.map { it.profile.displayName })
        assertEquals(listOf(1, 2, 3), board.map { it.rank })
        assertTrue(board[1].isMe)
    }

    @Test fun tiesShareRankAndNextRankSkips() {
        val board = Leaderboard.rank(p("me", "Me", 100, 5), listOf(p("a", "Ann", 100, 5), p("b", "Bo", 10)))
        assertEquals(listOf(1, 1, 3), board.map { it.rank })
    }

    @Test fun bestStreakBreaksXpTies() {
        val board = Leaderboard.rank(p("me", "Me", 100, 2), listOf(p("a", "Ann", 100, 9)))
        assertEquals("Ann", board[0].profile.displayName)
        assertEquals(listOf(1, 2), board.map { it.rank })
    }

    @Test fun meIsNotListedTwice() {
        val me = p("me", "Me", 100)
        assertEquals(1, Leaderboard.rank(me, listOf(me)).size)
    }
}

class SocialRepositoryTest {
    private val backend = FakeSocialBackend()
    private fun repo(random: Random = Random.Default) = SocialRepository(backend, random)
    private fun me() = Profile("me", "Me", "MECODE", 0, 1, 0)

    private fun addExistingUser(uid: String, code: String, xp: Int = 0) {
        backend.profiles[uid] = Profile(uid, uid.uppercase(), code, xp, 1, 0)
    }

    @Test fun joinCreatesValidCodeAndSavesProfile() {
        runBlocking {
            val profile = repo().join("  Sam ", null, xp = 40, level = 1, bestStreak = 3)
            assertTrue(FriendCode.isValid(profile.friendCode))
            assertEquals("Sam", profile.displayName)
            assertEquals(profile, backend.profiles["me"])
        }
    }

    @Test fun joinReusesExistingCode() {
        runBlocking {
            assertEquals("ABCDEF", repo().join("Sam", "ABCDEF", 0, 1, 0).friendCode)
        }
    }

    @Test fun joinRetriesWhenCodeIsTaken() {
        runBlocking {
            val taken = FriendCode.generate(Random(1))
            addExistingUser("other", taken)
            val profile = repo(Random(1)).join("Sam", null, 0, 1, 0)
            assertNotEquals(taken, profile.friendCode)
        }
    }

    @Test fun addFriendRejectsBadCodes() {
        runBlocking {
            assertTrue(repo().addFriendByCode(me(), "123") is AddFriendResult.InvalidCode)
            assertTrue(repo().addFriendByCode(me(), "MECODE") is AddFriendResult.Self)
            assertTrue(repo().addFriendByCode(me(), "ZZZZZZ") is AddFriendResult.NotFound)
        }
    }

    @Test fun addFriendThenAlreadyFriends() {
        runBlocking {
            addExistingUser("ann", "ANN234")
            val first = repo().addFriendByCode(me(), "ann-234")
            assertTrue(first is AddFriendResult.Added)
            assertTrue(repo().addFriendByCode(me(), "ANN234") is AddFriendResult.AlreadyFriends)
            assertEquals(listOf("ann"), backend.friendUids("me"))
        }
    }

    @Test fun friendLimitIsEnforced() {
        runBlocking {
            repeat(SocialRepository.MAX_FRIENDS) { backend.addFriend("me", "f$it") }
            addExistingUser("newbie", "NEW234")
            assertTrue(repo().addFriendByCode(me(), "NEW234") is AddFriendResult.LimitReached)
        }
    }

    @Test fun leaderboardRanksFriendsAndMe() {
        runBlocking {
            addExistingUser("ann", "ANN234", xp = 500)
            addExistingUser("bo", "BOB234", xp = 20)
            backend.addFriend("me", "ann")
            backend.addFriend("me", "bo")
            val board = repo().leaderboard(me().copy(xp = 100))
            assertEquals(listOf("ann", "me", "bo"), board.map { it.profile.uid })
        }
    }

    @Test fun removeFriendAndLeaveClearServerData() {
        runBlocking {
            addExistingUser("ann", "ANN234")
            backend.addFriend("me", "ann")
            backend.saveProfile(me())
            repo().removeFriend(me(), "ann")
            assertTrue(backend.friendUids("me").isEmpty())
            repo().leave(me())
            assertFalse(backend.profiles.containsKey("me"))
        }
    }
}
