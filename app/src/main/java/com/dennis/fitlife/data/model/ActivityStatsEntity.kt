package com.dennis.fitlife.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_stats")
data class ActivityStatsEntity(
    @PrimaryKey val id: Int = 1,
    val steps: Int,
    val caloriesBurned: Int,
    val waterIntakeMl: Int,
    val activeMinutes: Int
)
