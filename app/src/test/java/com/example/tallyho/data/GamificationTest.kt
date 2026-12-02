package com.example.tallyho.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationTest {

    private fun habit(id: Long, createdDay: Long = 0) = Habit(id, "H$id", 0, createdEpochDay = createdDay)

    @Test fun firstCheckInIsBasePlusOneStreakDay() {
        assertEquals(11, XpCalculator.award(newStreak = 1, harshWeather = false))
    }

    @Test fun streakBonusIsCapped() {
        assertEquals(20, XpCalculator.award(newStreak = 50, harshWeather = false))
    }

    @Test fun weatherBonusAddsFive() {
        assertEquals(16, XpCalculator.award(newStreak = 1, harshWeather = true))
    }

    @Test fun levelThresholds() {
        assertEquals(1, XpCalculator.level(0))
        assertEquals(1, XpCalculator.level(49))
        assertEquals(2, XpCalculator.level(50))
        assertEquals(2, XpCalculator.level(199))
        assertEquals(3, XpCalculator.level(200))
        assertEquals(4, XpCalculator.level(450))
    }

    @Test fun progressWithinLevel() {
        assertEquals(0f, XpCalculator.progressInLevel(50), 0.001f)    // start of level 2
        assertEquals(0.5f, XpCalculator.progressInLevel(125), 0.001f) // halfway between 50 and 200
    }

    @Test fun computeAddsCheckInXpAndQuestBonus() {
        // one habit, checked in on 3 days: every day is a perfect day (+5 +5 +10 = 20 quest XP per day)
        val completions = listOf(
            Completion(1, 1, xp = 11),
            Completion(1, 2, xp = 12),
            Completion(1, 3, xp = 18, weatherBonus = true)
        )
        val state = Gamification.compute(completions, listOf(habit(1)), bestStreak = 3)
        assertEquals(41 + 3 * 20, state.totalXp)
        assertEquals(2, state.level)
        assertEquals(99, state.xpToNext)
        assertEquals(3, state.perfectDays)
        assertTrue(state.badges.first { it.id == "first_step" }.earned)
        assertTrue(state.badges.first { it.id == "perfect_day" }.earned)
        assertFalse(state.badges.first { it.id == "week" }.earned)
    }

    @Test fun questBonusFormula() {
        assertEquals(0, Quests.bonusFor(done = 0, active = 3))
        assertEquals(5, Quests.bonusFor(done = 1, active = 3))   // check-in only
        assertEquals(10, Quests.bonusFor(done = 2, active = 3))  // check-in + half
        assertEquals(20, Quests.bonusFor(done = 3, active = 3))  // everything
        assertEquals(0, Quests.bonusFor(done = 0, active = 0))
    }

    @Test fun perfectDaysCountOnlyFullDays() {
        val habits = listOf(habit(1), habit(2))
        val completions = listOf(
            Completion(1, 1), Completion(2, 1), // day 1: both habits -> perfect
            Completion(1, 2)                    // day 2: one of two
        )
        assertEquals(1, Gamification.compute(completions, habits, 1).perfectDays)
    }

    @Test fun stormWarriorNeedsFiveWeatherCheckIns() {
        val storms = (1L..5L).map { Completion(1, it, xp = 16, weatherBonus = true) }
        assertTrue(Gamification.compute(storms, emptyList(), 5).badges.first { it.id == "storm" }.earned)
        assertFalse(Gamification.compute(storms.take(4), emptyList(), 4).badges.first { it.id == "storm" }.earned)
    }

    @Test fun sevenDayStreakUnlocksWeekWarrior() {
        assertTrue(Gamification.compute(emptyList(), emptyList(), 7).badges.first { it.id == "week" }.earned)
    }

    @Test fun titlesAndBuddiesGrowWithLevel() {
        assertEquals("Seedling", XpCalculator.title(1))
        assertEquals("Legend", XpCalculator.title(100))
        assertEquals("Egg", Buddies.forLevel(1).name)
        assertEquals("Chick", Buddies.forLevel(3).name)
        assertEquals("Dragon", Buddies.forLevel(12).name)
    }

    @Test fun dailyQuestsReflectProgress() {
        assertTrue(Quests.today(0, 3).none { it.done })
        assertEquals(listOf(true, false, false), Quests.today(1, 3).map { it.done })
        assertTrue(Quests.today(3, 3).all { it.done })
        assertTrue(Quests.today(0, 0).none { it.done })
    }
}
