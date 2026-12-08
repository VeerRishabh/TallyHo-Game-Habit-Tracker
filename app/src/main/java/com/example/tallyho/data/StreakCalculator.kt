package com.example.tallyho.data

/** Pure functions (no Android code) so they are easy to unit test. Days are epoch days. */
object StreakCalculator {

    /**
     * Number of consecutive completed days ending today.
     * If today isn't done yet, the streak is still alive if yesterday was done
     * (the user still has until midnight).
     */
    fun currentStreak(doneDays: Set<Long>, today: Long): Int {
        var day = if (today in doneDays) today else today - 1
        var count = 0
        while (day in doneDays) {
            count++
            day--
        }
        return count
    }

    /**
     * Share of the last [window] days (0f..1f) on which the habit was done. A habit younger than [window] days
     * is only judged over the days it has existed, so a brand-new habit is not unfairly low.
     */
    fun completionRate(doneDays: Set<Long>, createdDay: Long, today: Long, window: Int = 30): Float {
        val days = (today - createdDay + 1).coerceIn(1L, window.toLong()).toInt()
        val done = (0 until days).count { (today - it) in doneDays }
        return done.toFloat() / days
    }

    /** Longest run of consecutive days anywhere in the history. */
    fun longestStreak(doneDays: Set<Long>): Int {
        if (doneDays.isEmpty()) return 0
        val sorted = doneDays.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1) {
                run++
                if (run > best) best = run
            } else {
                run = 1
            }
        }
        return best
    }
}
