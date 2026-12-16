package com.dennis.fitlife.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_records")
data class WorkoutRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: String,
    val title: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val dateString: String,
    val timestamp: Long = System.currentTimeMillis()
)
