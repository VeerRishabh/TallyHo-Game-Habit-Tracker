package com.example.tallyho.work

import java.time.Duration
import java.time.LocalDateTime

/** Pure time maths for the reminder, kept separate so it can be unit tested on the JVM. */
object ReminderTime {
    /** Minutes from [now] until the next occurrence of [hour]:00 (today if still ahead, otherwise tomorrow). */
    fun minutesUntilNext(now: LocalDateTime, hour: Int): Long {
        var next = now.toLocalDate().atTime(hour, 0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next).toMinutes()
    }
}
