package com.example.tallyho.data

/** What the line chart needs to know about one habit. */
data class HabitDays(val createdEpochDay: Long, val doneDays: Set<Long>)

/** One point on the line chart: [done] habits completed on [epochDay] out of [goal] habits that existed that day. */
data class DayPoint(val epochDay: Long, val done: Int, val goal: Int)

enum class Trend { UP, STEADY, DOWN }

/** Pure functions (no Android code) that turn habit history into the numbers for the progression chart. */
object HabitSeries {
    /** One point per day for the last [days] days, oldest first, ending today. */
    fun dailyPoints(habits: List<HabitDays>, today: Long, days: Int): List<DayPoint> =
        (days - 1 downTo 0).map { offset ->
            val day = today - offset
            val done = habits.count { day in it.doneDays }
            val existing = habits.count { it.createdEpochDay <= day }
            DayPoint(day, done, goal = maxOf(existing, done))
        }

    fun averageDone(points: List<DayPoint>): Double =
        if (points.isEmpty()) 0.0 else points.map { it.done }.average()

    fun bestDay(points: List<DayPoint>): Int = points.maxOfOrNull { it.done } ?: 0

    /** Compares the average of the second half of the window with the first half. */
    fun trend(points: List<DayPoint>): Trend {
        if (points.size < 4) return Trend.STEADY
        val half = points.size / 2
        val first = points.take(half).map { it.done }.average()
        val second = points.takeLast(half).map { it.done }.average()
        return when {
            second - first > 0.15 -> Trend.UP
            first - second > 0.15 -> Trend.DOWN
            else -> Trend.STEADY
        }
    }
}
