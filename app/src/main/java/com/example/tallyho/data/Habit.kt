package com.example.tallyho.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One habit the user wants to build. Dates are stored as "epoch days" (days since 1970-01-01). */
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorArgb: Int,
    val frequency: String = "DAILY",
    val createdEpochDay: Long
)

/**
 * One row = "habit X was completed on day Y". The pair (habitId, epochDay) is unique.
 * [xp] is the points earned for that check-in and [weatherBonus] marks check-ins made in harsh weather
 * (both are used by the gamification system added in weeks 4 and 6).
 */
@Entity(
    tableName = "completions",
    primaryKeys = ["habitId", "epochDay"],
    foreignKeys = [ForeignKey(
        entity = Habit::class,
        parentColumns = ["id"],
        childColumns = ["habitId"],
        onDelete = ForeignKey.CASCADE // deleting a habit deletes its history
    )],
    indices = [Index("habitId")]
)
data class Completion(
    val habitId: Long,
    val epochDay: Long,
    val xp: Int = 0,
    val weatherBonus: Boolean = false
)
