package com.example.tallyho.work

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class ReminderTimeTest {
    private fun at(hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 11, 25, hour, minute)

    @Test fun laterTodayWhenHourIsAhead() {
        assertEquals(600L, ReminderTime.minutesUntilNext(at(10), 20))
    }

    @Test fun tomorrowWhenHourHasPassed() {
        assertEquals(23 * 60L, ReminderTime.minutesUntilNext(at(21), 20))
    }

    @Test fun exactlyOnTheHourMeansTomorrow() {
        assertEquals(24 * 60L, ReminderTime.minutesUntilNext(at(20), 20))
    }

    @Test fun minutesAreCounted() {
        assertEquals(30L, ReminderTime.minutesUntilNext(at(19, 30), 20))
    }
}
