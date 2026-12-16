package com.dennis.fitlife.data.model

import com.dennis.fitlife.R

data class User(
    val name: String = "Dennis Kiprotich",
    val email: String = "dennis@fitlife.com",
    val weightKg: Float = 70.0f,
    val heightCm: Int = 175,
    val age: Int = 26,
    val streakDays: Int = 5,
    val dailyStepGoal: Int = 10000,
    val dailyWaterGoalMl: Int = 3000,
    val profileImageUrl: String = ""
)

data class Exercise(
    val id: String,
    val title: String,
    val durationOrReps: String,
    val caloriesBurned: Int,
    val description: String,
    var isCompleted: Boolean = false
)

data class WorkoutCategory(
    val id: String,
    val title: String,
    val description: String,
    val level: String,
    val durationMinutes: Int,
    val estimatedCalories: Int,
    val imageUrl: String = "",
    val imageRes: Int = R.drawable.gym_workout1,
    val exercises: List<Exercise>
)

data class WeightRecord(
    val date: String,
    val weightKg: Float
)

data class ActivityStats(
    val steps: Int = 7420,
    val caloriesBurned: Int = 540,
    val waterIntakeMl: Int = 2250,
    val activeMinutes: Int = 45,
    val weightHistory: List<WeightRecord> = listOf(
        WeightRecord("Mon", 71.2f),
        WeightRecord("Tue", 71.0f),
        WeightRecord("Wed", 70.8f),
        WeightRecord("Thu", 70.5f),
        WeightRecord("Fri", 70.2f),
        WeightRecord("Sat", 70.0f)
    )
)
