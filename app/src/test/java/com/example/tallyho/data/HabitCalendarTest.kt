package com.example.tallyho.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HabitCalendarTest {

    @Test fun statusRules() {
        assertEquals(DayStatus.NONE, HabitCalendar.status(done = 0, active = 3))
        assertEquals(DayStatus.PARTIAL, HabitCalendar.status(done = 1, active = 3))
        assertEquals(DayStatus.PARTIAL, HabitCalendar.status(done = 2, active = 3))
        assertEquals(DayStatus.PERFECT, HabitCalendar.status(done = 3, active = 3))
        assertEquals(DayStatus.PERFECT, HabitCalendar.status(done = 2, active = 2))
        assertEquals(DayStatus.NONE, HabitCalendar.status(done = 0, active = 0))
    }

    @Test fun dayStatusOnlyCountsHabitsThatExistedThatDay() {
        // habit A exists from day 0, habit B from day 10
        val habits = listOf(HabitDays(0, setOf(5L, 12L)), HabitDays(10, setOf(12L)))
        assertEquals(DayStatus.PERFECT, HabitCalendar.dayStatus(habits, 5))   // only A existed, A done
        assertEquals(DayStatus.PERFECT, HabitCalendar.dayStatus(habits, 12))  // both existed, both done
        assertEquals(DayStatus.NONE, HabitCalendar.dayStatus(habits, 11))     // both existed, none done
        val oneOfTwo = listOf(HabitDays(0, setOf(20L)), HabitDays(0, emptySet()))
        assertEquals(DayStatus.PARTIAL, HabitCalendar.dayStatus(oneOfTwo, 20))
    }

    @Test fun monthStartingOnMondayHasNoLeadingBlanks() {
        val cells = HabitCalendar.monthCells(2021, 2) // 1 Feb 2021 was a Monday, 28 days
        assertEquals(28, cells.size)
        assertEquals(18659L, cells.first()) // epoch day of 1 Feb 2021
    }

    @Test fun monthStartingOnSundayHasSixLeadingBlanks() {
        val cells = HabitCalendar.monthCells(2021, 8) // 1 Aug 2021 was a Sunday, 31 days
        assertEquals(6, cells.takeWhile { it == null }.size)
        assertEquals(42, cells.size)
        assertNull(cells.last()) // padded to whole weeks
    }

    @Test fun monthGridAlwaysFillsWholeWeeks() {
        for (month in 1..12) assertEquals(0, HabitCalendar.monthCells(2026, month).size % 7)
    }

    @Test fun summaryCountsPerfectAndPartialDaysAndIgnoresTheFuture() {
        val cells = listOf<Long?>(null, 1L, 2L, 3L, 4L, 5L)
        val habits = listOf(HabitDays(0, setOf(1L, 2L, 4L)), HabitDays(0, setOf(1L, 4L)))
        // day 1: both done (perfect), day 2: one of two (partial), day 3: none, day 4: perfect, day 5 is after today
        val summary = HabitCalendar.summarize(habits, cells, today = 4L)
        assertEquals(MonthSummary(perfectDays = 2, partialDays = 1), summary)
    }
}
