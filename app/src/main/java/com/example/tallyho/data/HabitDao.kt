package com.example.tallyho.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    // Flow queries re-emit automatically whenever the table changes, so the UI updates itself.
    @Query("SELECT * FROM habits ORDER BY id")
    fun observeHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM completions")
    fun observeCompletions(): Flow<List<Completion>>

    @Insert
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletion(completion: Completion)

    @Query("DELETE FROM completions WHERE habitId = :habitId AND epochDay = :day")
    suspend fun deleteCompletion(habitId: Long, day: Long)

    // Used by the reminder worker in week 5
    @Query("SELECT COUNT(*) FROM habits")
    suspend fun habitCount(): Int

    @Query("SELECT COUNT(*) FROM completions WHERE epochDay = :day")
    suspend fun doneOn(day: Long): Int
}
