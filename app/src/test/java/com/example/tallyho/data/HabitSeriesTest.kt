package com.example.tallyho.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitSeriesTest {

    private fun habit(id: Long, name: String, color: Int) = Habit(id, name, color, createdEpochDay = 0)
    private val fitness = HabitCategories.all[0].colorArgb
    private val learning = HabitCategories.all[3].colorArgb

    // ---------- line chart data ----------

    @Test fun pointsCoverTheWindowOldestFirst() {
        val points = HabitSeries.dailyPoints(emptyList(), today = 100, days = 7)
        assertEquals(7, points.size)
        assertEquals(94L, points.first().epochDay)
        assertEquals(100L, points.last().epochDay)
    }

    @Test fun doneCountsHabitsCompletedThatDay() {
        val habits = listOf(HabitDays(0, setOf(99L, 100L)), HabitDays(0, setOf(100L)))
        val points = HabitSeries.dailyPoints(habits, today = 100, days = 3)
        assertEquals(listOf(0, 1, 2), points.map { it.done })
    }

    @Test fun goalCountsOnlyHabitsThatAlreadyExisted() {
        val habits = listOf(HabitDays(0, emptySet()), HabitDays(99, emptySet()))
        val points = HabitSeries.dailyPoints(habits, today = 100, days = 3)
        assertEquals(listOf(1, 2, 2), points.map { it.goal })
    }

    @Test fun noHabitsGivesZeros() {
        val points = HabitSeries.dailyPoints(emptyList(), today = 50, days = 5)
        assertTrue(points.all { it.done == 0 && it.goal == 0 })
    }

    @Test fun averageAndBestDay() {
        val points = listOf(DayPoint(1, 2, 3), DayPoint(2, 0, 3), DayPoint(3, 4, 4))
        assertEquals(2.0, HabitSeries.averageDone(points), 0.001)
        assertEquals(4, HabitSeries.bestDay(points))
        assertEquals(0.0, HabitSeries.averageDone(emptyList()), 0.001)
        assertEquals(0, HabitSeries.bestDay(emptyList()))
    }

    @Test fun trendIsUpWhenSecondHalfIsBetter() {
        val points = listOf(0, 0, 1, 2, 3, 3).mapIndexed { i, d -> DayPoint(i.toLong(), d, 3) }
        assertEquals(Trend.UP, HabitSeries.trend(points))
    }

    @Test fun trendIsDownWhenSecondHalfIsWorse() {
        val points = listOf(3, 3, 2, 1, 0, 0).mapIndexed { i, d -> DayPoint(i.toLong(), d, 3) }
        assertEquals(Trend.DOWN, HabitSeries.trend(points))
    }

    @Test fun trendIsSteadyForFlatOrShortData() {
        val flat = List(6) { DayPoint(it.toLong(), 2, 3) }
        assertEquals(Trend.STEADY, HabitSeries.trend(flat))
        assertEquals(Trend.STEADY, HabitSeries.trend(flat.take(3)))
    }

    // ---------- grouping habits by category ----------

    @Test fun groupsFollowTheCategoryOrder() {
        val items = listOf(habit(1, "Read", learning), habit(2, "Run", fitness))
        val groups = HabitGrouping.byCategory(items, { it.colorArgb }, { it.name })
        assertEquals(listOf("Fitness", "Learning"), groups.map { it.category?.name })
    }

    @Test fun habitsAreSortedByNameInsideAGroup() {
        val items = listOf(habit(1, "swim", fitness), habit(2, "Bike", fitness), habit(3, "Run", fitness))
        val group = HabitGrouping.byCategory(items, { it.colorArgb }, { it.name }).single()
        assertEquals(listOf("Bike", "Run", "swim"), group.items.map { it.name })
    }

    @Test fun customColoursGoInTheLastGroup() {
        val items = listOf(habit(1, "Odd one", 0x12345678), habit(2, "Run", fitness))
        val groups = HabitGrouping.byCategory(items, { it.colorArgb }, { it.name })
        assertEquals(2, groups.size)
        assertEquals(null, groups.last().category)
        assertEquals("Odd one", groups.last().items.single().name)
    }

    @Test fun noHabitsGivesNoGroups() {
        assertTrue(HabitGrouping.byCategory(emptyList<Habit>(), { it.colorArgb }, { it.name }).isEmpty())
    }
}
