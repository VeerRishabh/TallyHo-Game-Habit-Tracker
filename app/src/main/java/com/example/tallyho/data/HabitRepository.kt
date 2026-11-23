package com.example.tallyho.data

import java.time.LocalDate

/** Single access point to the data. ViewModels never talk to the DAO directly. */
class HabitRepository(private val dao: HabitDao) {
    val habits = dao.observeHabits()
    val completions = dao.observeCompletions()

    suspend fun addHabit(name: String, colorArgb: Int) {
        dao.insertHabit(
            Habit(name = name.trim(), colorArgb = colorArgb, createdEpochDay = LocalDate.now().toEpochDay())
        )
    }

    suspend fun updateHabit(habit: Habit, name: String, colorArgb: Int) {
        dao.updateHabit(habit.copy(name = name.trim(), colorArgb = colorArgb))
    }

    suspend fun deleteHabit(habit: Habit) = dao.deleteHabit(habit)

    suspend fun setCompleted(
        habitId: Long,
        epochDay: Long,
        done: Boolean,
        xp: Int = 0,
        weatherBonus: Boolean = false
    ) {
        if (done) dao.insertCompletion(Completion(habitId, epochDay, xp, weatherBonus))
        else dao.deleteCompletion(habitId, epochDay)
    }
}
