package com.example.tallyho.data

import kotlin.math.sqrt

/** XP rules and levels. Pure functions (no Android code) so they are easy to unit test. */
object XpCalculator {
    const val BASE_XP = 10            // every check-in
    const val MAX_STREAK_BONUS = 10   // +1 XP per streak day, capped
    const val WEATHER_BONUS = 5       // "Storm Warrior": checking in during harsh weather

    /** XP earned for one check-in. [newStreak] is the streak *including* this check-in. */
    fun award(newStreak: Int, harshWeather: Boolean): Int =
        BASE_XP + minOf(newStreak, MAX_STREAK_BONUS) + if (harshWeather) WEATHER_BONUS else 0

    /** Level 1 starts at 0 XP, level 2 at 50, level 3 at 200, level 4 at 450 ... (50 * (level-1)^2). */
    fun level(totalXp: Int): Int = sqrt(totalXp / 50.0).toInt() + 1

    fun xpForLevel(level: Int): Int = 50 * (level - 1) * (level - 1)

    /** 0f..1f progress through the current level. */
    fun progressInLevel(totalXp: Int): Float {
        val level = level(totalXp)
        val low = xpForLevel(level)
        val high = xpForLevel(level + 1)
        return (totalXp - low).toFloat() / (high - low)
    }
}

data class Badge(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val earned: Boolean
)

data class GameState(
    val totalXp: Int = 0,
    val level: Int = 1,
    val levelProgress: Float = 0f,
    val xpToNext: Int = XpCalculator.xpForLevel(2),
    val bestStreak: Int = 0,
    val badges: List<Badge> = emptyList()
)

object Gamification {
    fun compute(completions: List<Completion>, bestStreak: Int): GameState {
        val totalXp = completions.sumOf { it.xp }
        val checkIns = completions.size
        val stormCheckIns = completions.count { it.weatherBonus }
        val level = XpCalculator.level(totalXp)

        val badges = listOf(
            Badge("first_step", "First Step", "Check in for the first time", "\uD83C\uDF31", checkIns >= 1),
            Badge("week", "Week Warrior", "Reach a 7-day streak", "\uD83D\uDD25", bestStreak >= 7),
            Badge("month", "Month Master", "Reach a 30-day streak", "\uD83C\uDFC5", bestStreak >= 30),
            Badge("century", "Centurion", "Reach a 100-day streak", "\uD83D\uDCAF", bestStreak >= 100),
            Badge("fifty", "Dedicated", "Make 50 check-ins", "\uD83C\uDFAF", checkIns >= 50),
            // Needs the weather feature (week 6): checking in while the weather is harsh
            Badge("storm", "Storm Warrior", "Check in 5 times in harsh weather", "\u26C8\uFE0F", stormCheckIns >= 5)
        )

        return GameState(
            totalXp = totalXp,
            level = level,
            levelProgress = XpCalculator.progressInLevel(totalXp),
            xpToNext = XpCalculator.xpForLevel(level + 1) - totalXp,
            bestStreak = bestStreak,
            badges = badges
        )
    }
}
