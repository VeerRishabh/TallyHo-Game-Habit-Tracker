package com.example.tallyho.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory stand-in for the real DAO so the repository can be tested on the JVM (no device needed). */
class FakeHabitDao : HabitDao {
    private val habits = MutableStateFlow<List<Habit>>(emptyList())
    private val completions = MutableStateFlow<List<Completion>>(emptyList())
    private var nextId = 1L

    override fun observeHabits(): Flow<List<Habit>> = habits
    override fun observeCompletions(): Flow<List<Completion>> = completions

    override suspend fun insertHabit(habit: Habit): Long {
        val id = nextId++
        habits.value = habits.value + habit.copy(id = id)
        return id
    }

    override suspend fun updateHabit(habit: Habit) {
        habits.value = habits.value.map { if (it.id == habit.id) habit else it }
    }

    override suspend fun deleteHabit(habit: Habit) {
        habits.value = habits.value.filter { it.id != habit.id }
        completions.value = completions.value.filter { it.habitId != habit.id } // mimics CASCADE
    }

    override suspend fun insertCompletion(completion: Completion) {
        if (completion !in completions.value) completions.value = completions.value + completion
    }

    override suspend fun deleteCompletion(habitId: Long, day: Long) {
        completions.value = completions.value.filterNot { it.habitId == habitId && it.epochDay == day }
    }

    override suspend fun habitCount(): Int = habits.value.size
    override suspend fun doneOn(day: Long): Int = completions.value.count { it.epochDay == day }
}
