package com.example.tallyho.data

import kotlin.math.sqrt

/** XP rules, levels and titles. Pure functions (no Android code) so they are easy to unit test. */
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

    private val TITLES = listOf("Seedling", "Sprout", "Explorer", "Adventurer", "Hero", "Champion", "Master", "Legend")

    /** Friendly rank name for a level. */
    fun title(level: Int): String = TITLES[rankIndex(level)]

    /** 0..7, used to pick the rank medal image and the number of gems on it. */
    fun rankIndex(level: Int): Int = (level - 1).coerceIn(0, TITLES.lastIndex)
}

/** The little companion shown on the home screen; it grows as you level up. */
data class Buddy(val emoji: String, val name: String)

object Buddies {
    fun forLevel(level: Int): Buddy = when {
        level >= 12 -> Buddy("\uD83D\uDC09", "Dragon")
        level >= 8 -> Buddy("\uD83E\uDD89", "Owl")
        level >= 5 -> Buddy("\uD83E\uDD8A", "Fox")
        level >= 3 -> Buddy("\uD83D\uDC23", "Chick")
        else -> Buddy("\uD83E\uDD5A", "Egg")
    }
}

/** A small goal that refreshes every day. Rewards are added to your XP automatically. */
data class DailyQuest(val title: String, val rewardXp: Int, val done: Boolean)

object Quests {
    const val CHECK_IN_XP = 5
    const val HALF_XP = 5
    const val PERFECT_XP = 10

    /** The three quests for a day with [done] habits ticked out of [active] habits. */
    fun today(done: Int, active: Int): List<DailyQuest> = listOf(
        DailyQuest("Check in on a habit", CHECK_IN_XP, done >= 1),
        DailyQuest("Finish half of your habits", HALF_XP, active > 0 && done * 2 >= active),
        DailyQuest("Perfect day: finish them all", PERFECT_XP, active > 0 && done >= active)
    )

    /** Bonus XP earned by the quests of one day. */
    fun bonusFor(done: Int, active: Int): Int = today(done, active).filter { it.done }.sumOf { it.rewardXp }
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
    val perfectDays: Int = 0,
    val title: String = XpCalculator.title(1),
    val buddy: Buddy = Buddies.forLevel(1),
    val badges: List<Badge> = emptyList()
)

object Gamification {
    /**
     * Everything is calculated from the saved check-ins, so it can never get out of sync (and Undo just works).
     * Total XP = XP saved on each check-in + the daily quest bonuses.
     */
    fun compute(completions: List<Completion>, habits: List<Habit>, bestStreak: Int): GameState {
        var questXp = 0
        var perfectDays = 0
        for ((day, list) in completions.groupBy { it.epochDay }) {
            val done = list.size
            val active = habits.count { it.createdEpochDay <= day }.coerceAtLeast(done)
            questXp += Quests.bonusFor(done, active)
            if (done >= active) perfectDays++
        }

        val totalXp = completions.sumOf { it.xp } + questXp
        val checkIns = completions.size
        val stormCheckIns = completions.count { it.weatherBonus }
        val level = XpCalculator.level(totalXp)

        val badges = listOf(
            Badge("first_step", "First Step", "Check in for the first time", "\uD83C\uDF31", checkIns >= 1),
            Badge("perfect_day", "Perfect Day", "Finish every habit in one day", "\u2B50", perfectDays >= 1),
            Badge("week", "Week Warrior", "Reach a 7-day streak", "\uD83D\uDD25", bestStreak >= 7),
            Badge("fifty", "Dedicated", "Make 50 check-ins", "\uD83C\uDFAF", checkIns >= 50),
            Badge("hero", "Hero Rank", "Reach level 5", "\uD83E\uDDB8", level >= 5),
            Badge("month", "Month Master", "Reach a 30-day streak", "\uD83C\uDFC5", bestStreak >= 30),
            Badge("quest_master", "Quest Master", "Have 10 perfect days", "\uD83D\uDC51", perfectDays >= 10),
            // Needs the weather feature: checking in while the weather is harsh
            Badge("storm", "Storm Warrior", "Check in 5 times in harsh weather", "\u26C8\uFE0F", stormCheckIns >= 5),
            Badge("century", "Centurion", "Reach a 100-day streak", "\uD83D\uDCAF", bestStreak >= 100)
        )

        return GameState(
            totalXp = totalXp,
            level = level,
            levelProgress = XpCalculator.progressInLevel(totalXp),
            xpToNext = XpCalculator.xpForLevel(level + 1) - totalXp,
            bestStreak = bestStreak,
            perfectDays = perfectDays,
            title = XpCalculator.title(level),
            buddy = Buddies.forLevel(level),
            badges = badges
        )
    }
}
