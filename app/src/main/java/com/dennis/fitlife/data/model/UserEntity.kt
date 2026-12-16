package com.dennis.fitlife.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val name: String,
    val weightKg: Float,
    val heightCm: Int,
    val age: Int,
    val streakDays: Int,
    val dailyStepGoal: Int,
    val dailyWaterGoalMl: Int,
    val profileImageUrl: String
)
