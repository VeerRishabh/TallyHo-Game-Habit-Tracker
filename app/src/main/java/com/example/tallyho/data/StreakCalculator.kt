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
