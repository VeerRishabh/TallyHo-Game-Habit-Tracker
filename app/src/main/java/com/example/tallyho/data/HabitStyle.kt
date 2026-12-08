package com.example.tallyho.data

/**
 * What a habit's colour means. The colour you pick is the habit's category, so every colour in the app has a purpose.
 * Pure data (no Android code) so it is easy to test.
 */
data class HabitCategory(val colorArgb: Int, val name: String, val emoji: String, val meaning: String)

object HabitCategories {
    val all = listOf(
        HabitCategory(0xFFE53935.toInt(), "Fitness", "\uD83D\uDCAA", "Move your body: exercise, sport, stretching"),
        HabitCategory(0xFFFB8C00.toInt(), "Nutrition", "\uD83C\uDF4E", "Eat and drink well: water, fruit, healthy meals"),
        HabitCategory(0xFF43A047.toInt(), "Outdoors", "\uD83C\uDF33", "Fresh air: walks, nature, sunshine"),
        HabitCategory(0xFF1E88E5.toInt(), "Learning", "\uD83D\uDCDA", "Brain power: study, reading, new skills"),
        HabitCategory(0xFF8E24AA.toInt(), "Mind & Calm", "\uD83E\uDDD8", "Feel good: sleep, meditation, journaling"),
        HabitCategory(0xFF00897B.toInt(), "Home & Life", "\uD83C\uDFE0", "Get organised: chores, tidying, planning")
    )

    /** The category for a saved colour, or null for habits made before categories existed. */
    fun forColor(colorArgb: Int): HabitCategory? = all.firstOrNull { it.colorArgb == colorArgb }
}

/** The colour of a streak number gets "hotter" as the streak grows. */
data class StreakTier(val minDays: Int, val colorArgb: Int, val label: String)

object StreakTiers {
    val all = listOf(
        StreakTier(0, 0xFF8D8D8D.toInt(), "0"),      // grey: no streak yet
        StreakTier(1, 0xFF1E88E5.toInt(), "1+"),     // blue: just started
        StreakTier(3, 0xFF2E9E4F.toInt(), "3+"),     // green: building
        StreakTier(7, 0xFFF57C00.toInt(), "7+"),     // orange: a week!
        StreakTier(14, 0xFFE53935.toInt(), "14+"),   // red: blazing
        StreakTier(30, 0xFF8E24AA.toInt(), "30+"),   // purple: a month
        StreakTier(100, 0xFFB98700.toInt(), "100+")  // gold: legendary
    )

    fun forStreak(days: Int): StreakTier = all.last { days.coerceAtLeast(0) >= it.minDays }
}

/** Habits of one category, shown together under a heading. [category] is null for habits with a custom colour. */
data class CategoryGroup<T>(val category: HabitCategory?, val items: List<T>)

object HabitGrouping {
    /** Groups items by category in the order of [HabitCategories.all], sorted by name inside each group; custom colours go last. */
    fun <T> byCategory(items: List<T>, colorOf: (T) -> Int, nameOf: (T) -> String): List<CategoryGroup<T>> {
        val known = HabitCategories.all.mapNotNull { category ->
            val matching = items.filter { colorOf(it) == category.colorArgb }.sortedBy { nameOf(it).lowercase() }
            if (matching.isEmpty()) null else CategoryGroup(category, matching)
        }
        val other = items.filter { HabitCategories.forColor(colorOf(it)) == null }.sortedBy { nameOf(it).lowercase() }
        return if (other.isEmpty()) known else known + CategoryGroup(null, other)
    }
}
