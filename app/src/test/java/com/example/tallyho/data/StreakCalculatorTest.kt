package com.example.tallyho.data

import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {
    @Test fun emptyHistoryIsZero() {
        assertEquals(0, StreakCalculator.currentStreak(emptySet(), 10L))
        assertEquals(0, StreakCalculator.longestStreak(emptySet()))
    }

    @Test fun currentStreakCountsBackFromToday() {
        assertEquals(3, StreakCalculator.currentStreak(setOf(8L, 9L, 10L), 10L))
    }

    @Test fun streakSurvivesIfTodayNotDoneYet() {
        assertEquals(2, StreakCalculator.currentStreak(setOf(8L, 9L), 10L))
    }

    @Test fun streakBreaksAfterMissedDay() {
        assertEquals(0, StreakCalculator.currentStreak(setOf(5L, 6L), 10L))
    }

    @Test fun longestStreakFindsBestRun() {
        assertEquals(4, StreakCalculator.longestStreak(setOf(1L, 2L, 4L, 5L, 6L, 7L, 9L)))
    }
}
