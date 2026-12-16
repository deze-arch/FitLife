package com.dennis.fitlife.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_workout_logs")
data class DailyWorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseType: String,
    val sets: Int,
    val reps: Int,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val startTime: String,
    val endTime: String,
    val dateString: String,
    val timestamp: Long = System.currentTimeMillis()
)
