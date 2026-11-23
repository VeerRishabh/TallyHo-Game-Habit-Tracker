package com.example.tallyho.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitRepositoryTest {

    private fun newRepo() = HabitRepository(FakeHabitDao())

    @Test
    fun addHabit_trimsNameAndStoresIt() {
        runBlocking {
            val repo = newRepo()
            repo.addHabit("  Read  ", 123)
            val habits = repo.habits.first()
            assertEquals(1, habits.size)
            assertEquals("Read", habits[0].name)
            assertEquals(123, habits[0].colorArgb)
        }
    }

    @Test
    fun updateHabit_changesNameAndColour() {
        runBlocking {
            val repo = newRepo()
            repo.addHabit("Read", 1)
            val original = repo.habits.first()[0]
            repo.updateHabit(original, "Read books", 2)
            val updated = repo.habits.first()[0]
            assertEquals("Read books", updated.name)
            assertEquals(2, updated.colorArgb)
            assertEquals(original.id, updated.id)
        }
    }

    @Test
    fun setCompleted_addsAndRemovesCompletion() {
        runBlocking {
            val repo = newRepo()
            repo.addHabit("Read", 1)
            val id = repo.habits.first()[0].id
            repo.setCompleted(id, 100L, true)
            assertEquals(1, repo.completions.first().size)
            repo.setCompleted(id, 100L, false)
            assertTrue(repo.completions.first().isEmpty())
        }
    }

    @Test
    fun setCompleted_twiceDoesNotDuplicate() {
        runBlocking {
            val repo = newRepo()
            repo.addHabit("Read", 1)
            val id = repo.habits.first()[0].id
            repo.setCompleted(id, 100L, true)
            repo.setCompleted(id, 100L, true)
            assertEquals(1, repo.completions.first().size)
        }
    }

    @Test
    fun setCompleted_storesXpAndWeatherBonus() {
        runBlocking {
            val repo = newRepo()
            repo.addHabit("Run", 1)
            val id = repo.habits.first()[0].id
            repo.setCompleted(id, 100L, true, xp = 16, weatherBonus = true)
            val saved = repo.completions.first()[0]
            assertEquals(16, saved.xp)
            assertTrue(saved.weatherBonus)
        }
    }

    @Test
    fun deleteHabit_removesItsCompletions() {
        runBlocking {
            val repo = newRepo()
            repo.addHabit("Read", 1)
            val habit = repo.habits.first()[0]
            repo.setCompleted(habit.id, 100L, true)
            repo.deleteHabit(habit)
            assertTrue(repo.habits.first().isEmpty())
            assertTrue(repo.completions.first().isEmpty())
        }
    }
}
