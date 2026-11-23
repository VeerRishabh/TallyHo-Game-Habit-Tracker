package com.example.tallyho.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Runs on a device/emulator against a real (in-memory) Room database. */
@RunWith(AndroidJUnit4::class)
class HabitDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: HabitDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java
        ).build()
        dao = db.habitDao()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun insertAndReadHabit() {
        runBlocking {
            dao.insertHabit(Habit(name = "Read", colorArgb = 1, createdEpochDay = 10))
            val habits = dao.observeHabits().first()
            assertEquals(1, habits.size)
            assertEquals("Read", habits[0].name)
        }
    }

    @Test
    fun duplicateCompletionIsIgnored() {
        runBlocking {
            val id = dao.insertHabit(Habit(name = "Read", colorArgb = 1, createdEpochDay = 10))
            dao.insertCompletion(Completion(id, 20))
            dao.insertCompletion(Completion(id, 20))
            assertEquals(1, dao.observeCompletions().first().size)
        }
    }

    @Test
    fun deletingHabitCascadesToCompletions() {
        runBlocking {
            val id = dao.insertHabit(Habit(name = "Read", colorArgb = 1, createdEpochDay = 10))
            dao.insertCompletion(Completion(id, 20))
            dao.deleteHabit(dao.observeHabits().first()[0])
            assertTrue(dao.observeCompletions().first().isEmpty())
        }
    }

    @Test
    fun doneOnCountsOnlyThatDay() {
        runBlocking {
            val id = dao.insertHabit(Habit(name = "Read", colorArgb = 1, createdEpochDay = 10))
            dao.insertCompletion(Completion(id, 20))
            dao.insertCompletion(Completion(id, 21))
            assertEquals(1, dao.doneOn(20))
        }
    }
}
