package com.example.tallyho.data

import java.time.LocalDate

enum class DayStatus { PERFECT, PARTIAL, NONE }

data class MonthSummary(val perfectDays: Int, val partialDays: Int)

/** Pure functions (no Android code) behind the Progress calendar: gold perfect days, green partly-done days. */
object HabitCalendar {
    /**
     * PERFECT = every habit that existed that day was done, PARTIAL = some were done, NONE = nothing was ticked.
     * (Same rule as the perfect-day count used for XP and badges.)
     */
    fun status(done: Int, active: Int): DayStatus = when {
        done <= 0 -> DayStatus.NONE
        done >= active -> DayStatus.PERFECT
        else -> DayStatus.PARTIAL
    }

    fun dayStatus(habits: List<HabitDays>, day: Long): DayStatus =
        status(done = habits.count { day in it.doneDays }, active = habits.count { it.createdEpochDay <= day })

    /** Epoch days of a month laid out in whole weeks starting on Monday; null marks the empty cells around the month. */
    fun monthCells(year: Int, month: Int): List<Long?> {
        val first = LocalDate.of(year, month, 1)
        val cells = MutableList<Long?>(first.dayOfWeek.value - 1) { null } // Monday = 1
        for (offset in 0 until first.lengthOfMonth()) cells.add(first.toEpochDay() + offset)
        while (cells.size % 7 != 0) cells.add(null)
        return cells
    }

    /** Counts perfect and partly-done days in [cells], ignoring empty cells and days after [today]. */
    fun summarize(habits: List<HabitDays>, cells: List<Long?>, today: Long): MonthSummary {
        var perfect = 0
        var partial = 0
        for (day in cells.filterNotNull().filter { it <= today }) {
            when (dayStatus(habits, day)) {
                DayStatus.PERFECT -> perfect++
                DayStatus.PARTIAL -> partial++
                DayStatus.NONE -> Unit
            }
        }
        return MonthSummary(perfect, partial)
    }
}
