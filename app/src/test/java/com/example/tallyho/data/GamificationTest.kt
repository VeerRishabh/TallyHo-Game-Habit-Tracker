package com.example.tallyho.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationTest {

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
        assertEquals(0f, XpCalculator.progressInLevel(50), 0.001f)   // start of level 2
        assertEquals(0.5f, XpCalculator.progressInLevel(125), 0.001f) // halfway between 50 and 200
    }

    @Test fun computeSumsXpAndCountsBadges() {
        val completions = listOf(
            Completion(1, 1, xp = 11),
            Completion(1, 2, xp = 12),
            Completion(1, 3, xp = 18, weatherBonus = true)
        )
        val state = Gamification.compute(completions, bestStreak = 3)
        assertEquals(41, state.totalXp)
        assertEquals(1, state.level)
        assertEquals(9, state.xpToNext)
        assertTrue(state.badges.first { it.id == "first_step" }.earned)
        assertFalse(state.badges.first { it.id == "week" }.earned)
    }

    @Test fun stormWarriorNeedsFiveWeatherCheckIns() {
        val storms = (1L..5L).map { Completion(1, it, xp = 16, weatherBonus = true) }
        assertTrue(Gamification.compute(storms, 5).badges.first { it.id == "storm" }.earned)
        assertFalse(Gamification.compute(storms.take(4), 4).badges.first { it.id == "storm" }.earned)
    }

    @Test fun sevenDayStreakUnlocksWeekWarrior() {
        assertTrue(Gamification.compute(emptyList(), 7).badges.first { it.id == "week" }.earned)
    }
}
