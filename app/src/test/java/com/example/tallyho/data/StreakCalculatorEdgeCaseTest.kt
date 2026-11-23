package com.example.tallyho.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Extra boundary cases added during week 7 testing. */
class StreakCalculatorEdgeCaseTest {
    @Test fun singleDayToday() {
        assertEquals(1, StreakCalculator.currentStreak(setOf(10L), 10L))
        assertEquals(1, StreakCalculator.longestStreak(setOf(10L)))
    }

    @Test fun onlyYesterdayStillCountsAsOne() {
        assertEquals(1, StreakCalculator.currentStreak(setOf(9L), 10L))
    }

    @Test fun gapSplitsStreaksAndCurrentUsesLatestRun() {
        val days = setOf(1L, 2L, 3L, 5L, 6L)
        assertEquals(2, StreakCalculator.currentStreak(days, 6L))
        assertEquals(3, StreakCalculator.longestStreak(days))
    }

    @Test fun hundredDayStreak() {
        val days = (1L..100L).toSet()
        assertEquals(100, StreakCalculator.currentStreak(days, 100L))
        assertEquals(100, StreakCalculator.longestStreak(days))
    }

    @Test fun missedTwoDaysBreaksStreak() {
        assertEquals(0, StreakCalculator.currentStreak(setOf(7L, 8L), 10L))
    }
}
