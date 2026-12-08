package com.example.tallyho.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HabitStyleTest {

    @Test fun streakTiersPickTheRightBand() {
        assertEquals("0", StreakTiers.forStreak(0).label)
        assertEquals("1+", StreakTiers.forStreak(1).label)
        assertEquals("1+", StreakTiers.forStreak(2).label)
        assertEquals("3+", StreakTiers.forStreak(3).label)
        assertEquals("3+", StreakTiers.forStreak(6).label)
        assertEquals("7+", StreakTiers.forStreak(7).label)
        assertEquals("14+", StreakTiers.forStreak(14).label)
        assertEquals("30+", StreakTiers.forStreak(99).label)
        assertEquals("100+", StreakTiers.forStreak(100).label)
        assertEquals("100+", StreakTiers.forStreak(5000).label)
    }

    @Test fun negativeStreakIsTreatedAsZero() {
        assertEquals("0", StreakTiers.forStreak(-3).label)
    }

    @Test fun everyTierHasItsOwnColour() {
        val colours = StreakTiers.all.map { it.colorArgb }
        assertEquals(colours.size, colours.toSet().size)
    }

    @Test fun categoriesHaveUniqueColoursAndNames() {
        assertEquals(6, HabitCategories.all.size)
        assertEquals(6, HabitCategories.all.map { it.colorArgb }.toSet().size)
        assertEquals(6, HabitCategories.all.map { it.name }.toSet().size)
    }

    @Test fun forColorFindsCategoryOrNull() {
        val fitness = HabitCategories.all.first()
        assertNotNull(HabitCategories.forColor(fitness.colorArgb))
        assertEquals("Fitness", HabitCategories.forColor(fitness.colorArgb)?.name)
        assertNull(HabitCategories.forColor(0x12345678))
    }

    @Test fun completionRateAllDone() {
        val days = (71L..100L).toSet() // 30 days up to today=100
        assertEquals(1f, StreakCalculator.completionRate(days, createdDay = 0, today = 100), 0.001f)
    }

    @Test fun completionRateForNewHabitUsesDaysSinceCreated() {
        // created yesterday (day 99), today 100: 2 days old, done once -> 50%
        assertEquals(0.5f, StreakCalculator.completionRate(setOf(100L), createdDay = 99, today = 100), 0.001f)
    }

    @Test fun completionRateIgnoresDaysOutsideTheWindow() {
        // only day 10 is done, but today is day 100 and the habit is old, so it counts for nothing
        assertEquals(0f, StreakCalculator.completionRate(setOf(10L), createdDay = 0, today = 100), 0.001f)
        assertEquals(0.5f, StreakCalculator.completionRate((86L..100L).toSet(), createdDay = 0, today = 100), 0.001f)
    }

    @Test fun rankIndexIsClamped() {
        assertEquals(0, XpCalculator.rankIndex(1))
        assertEquals(2, XpCalculator.rankIndex(3))
        assertEquals(7, XpCalculator.rankIndex(8))
        assertEquals(7, XpCalculator.rankIndex(50))
        assertNotEquals(XpCalculator.rankIndex(1), XpCalculator.rankIndex(2))
    }
}
