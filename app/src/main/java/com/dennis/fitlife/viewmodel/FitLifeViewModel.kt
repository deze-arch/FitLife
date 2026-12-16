package com.dennis.fitlife.viewmodel

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dennis.fitlife.R
import com.dennis.fitlife.data.local.FitLifeDatabase
import com.dennis.fitlife.data.model.ActivityStats
import com.dennis.fitlife.data.model.ActivityStatsEntity
import com.dennis.fitlife.data.model.DailyWorkoutLogEntity
import com.dennis.fitlife.data.model.Exercise
import com.dennis.fitlife.data.model.User
import com.dennis.fitlife.data.model.UserEntity
import com.dennis.fitlife.data.model.WeightRecord
import com.dennis.fitlife.data.model.WeightRecordEntity
import com.dennis.fitlife.data.model.WorkoutCategory
import com.dennis.fitlife.data.model.WorkoutRecordEntity
import com.dennis.fitlife.data.remote.FitnessTipDto
import com.dennis.fitlife.data.repository.FitLifeRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppScreen {
    SPLASH,
    ONBOARDING,
    LOGIN,
    REGISTRATION,
    REGISTER,
    HOME,
    WORKOUT,
    WORKOUTS,
    WORKOUT_DETAIL,
    WORKOUT_DETAILS,
    ACTIVE_WORKOUT,
    ACTIVITY,
    CALORIES,
    WATER,
    PROGRESS,
    PROFILE,
    SETTINGS,
    DAILY_TRACKER,
    WORKOUT_ANALYSIS,
    FITNESS_REPORT,
    WORKOUT_CALENDAR
}

class FitLifeViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {
    private val repository: FitLifeRepository
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private var baselineSteps = -1
    private val prefs = application.getSharedPreferences("fitlife_prefs", Context.MODE_PRIVATE)
    private val firestore = FirebaseFirestore.getInstance()

    var isAuthenticated by mutableStateOf(false)
        private set

    var currentScreen by mutableStateOf(AppScreen.SPLASH)
        private set

    var currentUser by mutableStateOf(User())
        private set

    var activityStats by mutableStateOf(ActivityStats())
        private set

    var workoutCategories by mutableStateOf(getSampleWorkouts())
        private set

    var selectedCategory by mutableStateOf<WorkoutCategory?>(null)
        private set

    var activeWorkout by mutableStateOf<WorkoutCategory?>(null)
        private set

    var workoutTimerSeconds by mutableStateOf(0)
        private set

    var isWorkoutRunning by mutableStateOf(false)
        private set

    var remoteTips by mutableStateOf<List<FitnessTipDto>>(emptyList())
        private set

    var dailyWorkoutLogs by mutableStateOf<List<DailyWorkoutLogEntity>>(emptyList())
        private set

    init {
        val database = FitLifeDatabase.getDatabase(application)
        repository = FitLifeRepository(
            userDao = database.userDao(),
            workoutRecordDao = database.workoutRecordDao(),
            weightRecordDao = database.weightRecordDao(),
            activityStatsDao = database.activityStatsDao(),
            dailyWorkoutLogDao = database.dailyWorkoutLogDao()
        )

        // Check automatic daily reset
        checkDailyReset()
        checkStreakOnStartup()

        // Register step counter sensor
        stepSensor?.let { sensor ->
            sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }

        // Set dynamic auth email if available
        val authEmail = FirebaseAuth.getInstance().currentUser?.email
        if (!authEmail.isNullOrBlank()) {
            currentUser = currentUser.copy(email = authEmail)
        }

        viewModelScope.launch {
            repository.dailyWorkoutLogsFlow.collectLatest { logs ->
                dailyWorkoutLogs = logs
            }
        }
        
        viewModelScope.launch {
            repository.userFlow.collectLatest { entity ->
                if (entity != null) {
                    val emailVal = FirebaseAuth.getInstance().currentUser?.email ?: entity.email
                    currentUser = User(
                        name = entity.name,
                        email = emailVal,
                        weightKg = entity.weightKg,
                        heightCm = entity.heightCm,
                        age = entity.age,
                        streakDays = entity.streakDays,
                        dailyStepGoal = entity.dailyStepGoal,
                        dailyWaterGoalMl = entity.dailyWaterGoalMl,
                        profileImageUrl = entity.profileImageUrl
                    )
                }
            }
        }

        viewModelScope.launch {
            repository.activityStatsFlow.collectLatest { entity ->
                if (entity != null) {
                    activityStats = activityStats.copy(
                        steps = entity.steps,
                        caloriesBurned = entity.caloriesBurned,
                        waterIntakeMl = entity.waterIntakeMl,
                        activeMinutes = entity.activeMinutes
                    )
                } else {
                    saveActivityStatsToDb()
                }
            }
        }

        viewModelScope.launch {
            repository.weightRecordsFlow.collectLatest { records ->
                if (records.isNotEmpty()) {
                    val history = records.map { WeightRecord(it.date, it.weightKg) }
                    activityStats = activityStats.copy(weightHistory = history)
                } else {
                    activityStats.weightHistory.forEach { record ->
                        repository.saveWeightRecord(
                            WeightRecordEntity(
                                date = record.date,
                                weightKg = record.weightKg
                            )
                        )
                    }
                }
            }
        }

        fetchRemoteTips()
    }

    private fun checkDailyReset() {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())
        val lastDate = prefs.getString("last_active_date", todayStr) ?: todayStr

        if (lastDate != todayStr) {
            // New day detected: reset volatile daily stats to 0, save yesterday's report to Firestore
            saveReportToFirestore(lastDate)
            activityStats = activityStats.copy(
                steps = 0,
                caloriesBurned = 0,
                waterIntakeMl = 0,
                activeMinutes = 0
            )
            saveActivityStatsToDb()
            prefs.edit().putString("last_active_date", todayStr).apply()
        } else {
            prefs.edit().putString("last_active_date", todayStr).apply()
        }
    }

    private fun saveReportToFirestore(dateStr: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val reportMap = mapOf(
            "date" to dateStr,
            "steps" to activityStats.steps,
            "caloriesBurned" to activityStats.caloriesBurned,
            "waterIntakeMl" to activityStats.waterIntakeMl,
            "activeMinutes" to activityStats.activeMinutes,
            "stepGoal" to currentUser.dailyStepGoal,
            "waterGoal" to currentUser.dailyWaterGoalMl,
            "timestamp" to System.currentTimeMillis()
        )
        firestore.collection("Users").document(uid).collection("reports").document(dateStr).set(reportMap)
    }

    private fun syncStatsToFirestore() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())
        val map = mapOf(
            "steps" to activityStats.steps,
            "caloriesBurned" to activityStats.caloriesBurned,
            "waterIntakeMl" to activityStats.waterIntakeMl,
            "activeMinutes" to activityStats.activeMinutes,
            "updatedAt" to System.currentTimeMillis()
        )
        firestore.collection("Users").document(uid).collection("dailyStats").document(todayStr).set(map)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalSteps = event.values[0].toInt()
            if (baselineSteps < 0) {
                baselineSteps = totalSteps
            }
            val delta = totalSteps - baselineSteps
            if (delta > 0) {
                val newSteps = activityStats.steps + delta
                val newCals = activityStats.caloriesBurned + (delta * 0.04).toInt()
                activityStats = activityStats.copy(
                    steps = newSteps,
                    caloriesBurned = newCals
                )
                saveActivityStatsToDb()
                syncStatsToFirestore()
                baselineSteps = totalSteps
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onCleared() {
        super.onCleared()
        sensorManager?.unregisterListener(this)
    }

    private fun fetchRemoteTips() {
        viewModelScope.launch {
            remoteTips = repository.fetchTips()
        }
    }

    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
    }

    fun login(email: String, pass: String) {
        if (email.isNotBlank()) {
            currentUser = currentUser.copy(email = email)
        }
        isAuthenticated = true
        currentScreen = AppScreen.HOME
        saveUserToDb()
    }

    fun register(name: String, email: String, pass: String) {
        if (name.isNotBlank()) {
            currentUser = currentUser.copy(name = name, email = email)
        }
        isAuthenticated = true
        currentScreen = AppScreen.HOME
        saveUserToDb()
    }

    fun logout() {
        isAuthenticated = false
        isWorkoutRunning = false
        workoutJob?.cancel()
        currentScreen = AppScreen.LOGIN
    }

    fun updateProfile(name: String, weight: Float, height: Int, age: Int) {
        currentUser = currentUser.copy(
            name = name,
            weightKg = weight,
            heightCm = height,
            age = age
        )
        saveUserToDb()
    }

    fun updateProfileImage(imageUrl: String) {
        currentUser = currentUser.copy(profileImageUrl = imageUrl)
        saveUserToDb()
    }

    private fun saveUserToDb() {
        viewModelScope.launch {
            val entity = UserEntity(
                email = currentUser.email,
                name = currentUser.name,
                weightKg = currentUser.weightKg,
                heightCm = currentUser.heightCm,
                age = currentUser.age,
                streakDays = currentUser.streakDays,
                dailyStepGoal = currentUser.dailyStepGoal,
                dailyWaterGoalMl = currentUser.dailyWaterGoalMl,
                profileImageUrl = currentUser.profileImageUrl
            )
            repository.saveUser(entity)
            syncUserToFirebase()
        }
    }

    private fun saveActivityStatsToDb() {
        viewModelScope.launch {
            val entity = ActivityStatsEntity(
                id = 1,
                steps = activityStats.steps,
                caloriesBurned = activityStats.caloriesBurned,
                waterIntakeMl = activityStats.waterIntakeMl,
                activeMinutes = activityStats.activeMinutes
            )
            repository.saveActivityStats(entity)
            syncStatsToFirebase()
            syncStatsToFirestore()
        }
    }

    fun incrementWater(amountMl: Int = 250) {
        val newWater = activityStats.waterIntakeMl + amountMl
        activityStats = activityStats.copy(waterIntakeMl = newWater)
        saveActivityStatsToDb()
    }

    fun addSteps(stepCount: Int = 500) {
        val newSteps = activityStats.steps + stepCount
        val newCalories = activityStats.caloriesBurned + (stepCount * 0.04).toInt()
        activityStats = activityStats.copy(
            steps = newSteps,
            caloriesBurned = newCalories
        )
        saveActivityStatsToDb()
    }

    fun selectCategory(category: WorkoutCategory) {
        selectedCategory = category
        currentScreen = AppScreen.WORKOUT_DETAILS
    }

    private var workoutJob: Job? = null

    fun startWorkout(category: WorkoutCategory) {
        activeWorkout = category.copy(exercises = category.exercises.map { it.copy(isCompleted = false) })
        workoutTimerSeconds = 0
        isWorkoutRunning = true
        currentScreen = AppScreen.ACTIVE_WORKOUT

        workoutJob?.cancel()
        workoutJob = viewModelScope.launch {
            while (isWorkoutRunning) {
                delay(1000L)
                workoutTimerSeconds++
            }
        }
    }

    fun toggleExerciseCompletion(exerciseId: String) {
        activeWorkout?.let { workout ->
            val updatedExercises = workout.exercises.map { ex ->
                if (ex.id == exerciseId) ex.copy(isCompleted = !ex.isCompleted) else ex
            }
            activeWorkout = workout.copy(exercises = updatedExercises)

            val allCompleted = updatedExercises.isNotEmpty() && updatedExercises.all { it.isCompleted }
            if (allCompleted) {
                isWorkoutRunning = false
                workoutJob?.cancel()
            } else if (!isWorkoutRunning) {
                isWorkoutRunning = true
                workoutJob?.cancel()
                workoutJob = viewModelScope.launch {
                    while (isWorkoutRunning) {
                        delay(1000L)
                        workoutTimerSeconds++
                    }
                }
            }
        }
    }

    fun finishWorkout() {
        isWorkoutRunning = false
        workoutJob?.cancel()
        activeWorkout?.let { workout ->
            val caloriesGained = workout.estimatedCalories
            val minutesGained = workout.durationMinutes
            activityStats = activityStats.copy(
                caloriesBurned = activityStats.caloriesBurned + caloriesGained,
                activeMinutes = activityStats.activeMinutes + minutesGained
            )
            saveActivityStatsToDb()

            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            viewModelScope.launch {
                val record = WorkoutRecordEntity(
                    categoryId = workout.id,
                    title = workout.title,
                    durationMinutes = minutesGained,
                    caloriesBurned = caloriesGained,
                    dateString = dateStr
                )
                repository.saveWorkoutRecord(record)
            }
            syncWorkoutToFirebase(workout.title, minutesGained, caloriesGained, dateStr)
            evaluateAndUpdateStreak()
        }
        currentScreen = AppScreen.HOME
    }

    fun addWeightEntry(weight: Float) {
        currentUser = currentUser.copy(weightKg = weight)
        val today = "Today"
        val updatedHistory = activityStats.weightHistory + WeightRecord(today, weight)
        activityStats = activityStats.copy(weightHistory = updatedHistory)
        saveUserToDb()

        viewModelScope.launch {
            val record = WeightRecordEntity(
                date = today,
                weightKg = weight
            )
            repository.saveWeightRecord(record)
        }
        syncWeightToFirebase(today, weight)
    }

    fun logDailyWorkout(
        exerciseType: String,
        sets: Int,
        reps: Int,
        durationMinutes: Int,
        calories: Int,
        startTime: String,
        endTime: String,
        dateString: String = "Today"
    ) {
        viewModelScope.launch {
            val log = DailyWorkoutLogEntity(
                exerciseType = exerciseType,
                sets = sets,
                reps = reps,
                durationMinutes = durationMinutes,
                caloriesBurned = calories,
                startTime = startTime,
                endTime = endTime,
                dateString = dateString
            )
            repository.saveDailyWorkoutLog(log)
            activityStats = activityStats.copy(
                caloriesBurned = activityStats.caloriesBurned + calories,
                activeMinutes = activityStats.activeMinutes + durationMinutes
            )
            saveActivityStatsToDb()
        }
    }

    private fun syncUserToFirebase() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val map = mapOf(
            "name" to currentUser.name,
            "email" to currentUser.email,
            "weightKg" to currentUser.weightKg,
            "heightCm" to currentUser.heightCm,
            "age" to currentUser.age,
            "streakDays" to currentUser.streakDays,
            "dailyStepGoal" to currentUser.dailyStepGoal,
            "dailyWaterGoalMl" to currentUser.dailyWaterGoalMl,
            "profileImageUrl" to currentUser.profileImageUrl
        )
        FirebaseDatabase.getInstance().reference.child("Users").child(uid).child("profile").setValue(map)
    }

    private fun syncStatsToFirebase() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val map = mapOf(
            "steps" to activityStats.steps,
            "caloriesBurned" to activityStats.caloriesBurned,
            "waterIntakeMl" to activityStats.waterIntakeMl,
            "activeMinutes" to activityStats.activeMinutes
        )
        FirebaseDatabase.getInstance().reference.child("Users").child(uid).child("activityStats").setValue(map)
    }

    private fun syncWorkoutToFirebase(title: String, duration: Int, calories: Int, date: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val map = mapOf(
            "title" to title,
            "durationMinutes" to duration,
            "caloriesBurned" to calories,
            "date" to date
        )
        FirebaseDatabase.getInstance().reference.child("Users").child(uid).child("workouts").push().setValue(map)
    }

    private fun syncWeightToFirebase(date: String, weight: Float) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val map = mapOf(
            "date" to date,
            "weightKg" to weight
        )
        FirebaseDatabase.getInstance().reference.child("Users").child(uid).child("weightHistory").push().setValue(map)
    }

    private fun checkStreakOnStartup() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())

        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, -1)
        val yesterdayStr = dateFormat.format(cal.time)

        val userRef = FirebaseDatabase.getInstance().reference.child("Users").child(uid).child("profile")
        userRef.get().addOnSuccessListener { snapshot ->
            val lastWorkoutDate = snapshot.child("lastWorkoutDate").getValue(String::class.java) ?: ""
            var currentStreak = snapshot.child("streakDays").getValue(Int::class.java) ?: currentUser.streakDays

            if (lastWorkoutDate.isNotBlank() && lastWorkoutDate != todayStr && lastWorkoutDate != yesterdayStr) {
                currentStreak = 0
                currentUser = currentUser.copy(streakDays = currentStreak)
                userRef.child("streakDays").setValue(currentStreak)
                saveUserToDb()
            } else if (lastWorkoutDate.isNotBlank()) {
                currentUser = currentUser.copy(streakDays = currentStreak)
            }
        }
    }

    private fun evaluateAndUpdateStreak() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())

        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, -1)
        val yesterdayStr = dateFormat.format(cal.time)

        val userRef = FirebaseDatabase.getInstance().reference.child("Users").child(uid).child("profile")
        userRef.get().addOnSuccessListener { snapshot ->
            val lastWorkoutDate = snapshot.child("lastWorkoutDate").getValue(String::class.java) ?: ""
            var currentStreak = snapshot.child("streakDays").getValue(Int::class.java) ?: currentUser.streakDays

            if (lastWorkoutDate.isNotBlank()) {
                if (lastWorkoutDate == todayStr) {
                    // Same day: streak doesn't increase again
                } else if (lastWorkoutDate == yesterdayStr) {
                    // Consecutive day: increment by 1
                    currentStreak += 1
                } else {
                    // Missed day: start new streak at 1
                    currentStreak = 1
                }
            } else {
                currentStreak = 1
            }

            currentUser = currentUser.copy(streakDays = currentStreak)
            val updates = mapOf(
                "streakDays" to currentStreak,
                "lastWorkoutDate" to todayStr
            )
            userRef.updateChildren(updates)
            saveUserToDb()
        }
    }

    private fun getSampleWorkouts(): List<WorkoutCategory> {
        return listOf(
            WorkoutCategory(
                id = "w1",
                title = "Full Body Fat Burn",
                description = "High intensity interval training to shred fat and boost endurance.",
                level = "Intermediate",
                durationMinutes = 30,
                estimatedCalories = 320,
                imageRes = R.drawable.gym_workout1,
                exercises = listOf(
                    Exercise("e1", "Jumping Jacks", "45 seconds", 50, "Full body warm up movement."),
                    Exercise("e2", "Burpees", "3 sets x 10 reps", 80, "Explosive full body exercise."),
                    Exercise("e3", "Mountain Climbers", "60 seconds", 60, "Core and cardio burner."),
                    Exercise("e4", "High Knees", "45 seconds", 50, "Cardio and agility builder."),
                    Exercise("e5", "Plank Shoulder Taps", "60 seconds", 80, "Core stability and shoulder strength.")
                )
            ),
            WorkoutCategory(
                id = "w2",
                title = "Core & Abs Crusher",
                description = "Strengthen your core, sculpt abs, and improve posture.",
                level = "Beginner",
                durationMinutes = 20,
                estimatedCalories = 180,
                imageRes = R.drawable.gym_workout2,
                exercises = listOf(
                    Exercise("e6", "Crunches", "3 sets x 15 reps", 40, "Classic upper abdominal contraction."),
                    Exercise("e7", "Russian Twists", "3 sets x 20 reps", 50, "Obliques and rotational stability."),
                    Exercise("e8", "Leg Raises", "3 sets x 12 reps", 50, "Lower abdominal builder."),
                    Exercise("e9", "Plank Hold", "45 seconds", 40, "Total core endurance isometric hold.")
                )
            ),
            WorkoutCategory(
                id = "w3",
                title = "Upper Body Strength",
                description = "Build chest, shoulders, arms, and back definition.",
                level = "Advanced",
                durationMinutes = 40,
                estimatedCalories = 400,
                imageRes = R.drawable.weightlifting1,
                exercises = listOf(
                    Exercise("e10", "Push-ups", "3 sets x 12 reps", 90, "Chest and triceps builder."),
                    Exercise("e11", "Pike Push-ups", "3 sets x 10 reps", 80, "Shoulder and upper chest focus."),
                    Exercise("e12", "Tricep Dips", "3 sets x 12 reps", 70, "Tricep strength and toning."),
                    Exercise("e13", "Arm Circles", "60 seconds", 40, "Shoulder mobility and endurance."),
                    Exercise("e14", "Diamond Push-ups", "3 sets x 8 reps", 120, "Advanced tricep and inner chest.")
                )
            ),
            WorkoutCategory(
                id = "w4",
                title = "Lower Body & Glutes",
                description = "Tone thighs, strengthen legs, and shape glutes effectively.",
                level = "Intermediate",
                durationMinutes = 35,
                estimatedCalories = 350,
                imageRes = R.drawable.weightlifting2,
                exercises = listOf(
                    Exercise("e15", "Bodyweight Squats", "3 sets x 15 reps", 80, "Quadriceps and glute foundation."),
                    Exercise("e16", "Lunges", "3 sets x 12 reps each", 90, "Balance and leg strength."),
                    Exercise("e17", "Glute Bridges", "3 sets x 15 reps", 70, "Glute isolation and hip drive."),
                    Exercise("e18", "Jump Squats", "3 sets x 10 reps", 110, "Explosive lower body power.")
                )
            ),
            WorkoutCategory(
                id = "w5",
                title = "Morning Yoga & Stretch",
                description = "Improve flexibility, release tension, and energize your day.",
                level = "All Levels",
                durationMinutes = 20,
                estimatedCalories = 120,
                imageRes = R.drawable.yogaandstretching1,
                exercises = listOf(
                    Exercise("e19", "Cat-Cow Stretch", "60 seconds", 30, "Spine mobility and relaxation."),
                    Exercise("e20", "Downward Dog", "60 seconds", 40, "Hamstring and shoulder stretch."),
                    Exercise("e21", "Warrior Pose", "45 seconds each", 30, "Lower body stability and focus."),
                    Exercise("e22", "Child's Pose", "60 seconds", 20, "Lower back release and calming.")
                )
            ),
            WorkoutCategory(
                id = "w6",
                title = "Cardio & Endurance Run",
                description = "Boost cardiovascular health and build stamina with running drills.",
                level = "Intermediate",
                durationMinutes = 30,
                estimatedCalories = 310,
                imageRes = R.drawable.running1,
                exercises = listOf(
                    Exercise("e23", "Paced Jogging", "10 minutes", 100, "Steady state aerobic warm-up."),
                    Exercise("e24", "High-Intensity Sprints", "5 sets x 30s", 120, "Maximal effort cardio intervals."),
                    Exercise("e25", "Cool Down Walk", "5 minutes", 40, "Recovery and heart rate lowering.")
                )
            ),
            WorkoutCategory(
                id = "w7",
                title = "Heavy Powerlifting",
                description = "Build raw power and muscle density with compound strength exercises.",
                level = "Advanced",
                durationMinutes = 45,
                estimatedCalories = 450,
                imageRes = R.drawable.weightlifting3,
                exercises = listOf(
                    Exercise("e26", "Barbell Deadlifts", "4 sets x 6 reps", 150, "Posterior chain compound movement."),
                    Exercise("e27", "Heavy Bench Press", "4 sets x 8 reps", 140, "Upper body pushing power."),
                    Exercise("e28", "Overhead Press", "3 sets x 8 reps", 100, "Deltoid and core stability.")
                )
            ),
            WorkoutCategory(
                id = "w8",
                title = "Flexibility Yoga Flow",
                description = "Deep muscle stretching and mindfulness flow for complete body restoration.",
                level = "All Levels",
                durationMinutes = 25,
                estimatedCalories = 140,
                imageRes = R.drawable.yogaandstretching2,
                exercises = listOf(
                    Exercise("e29", "Sun Salutations", "5 rounds", 50, "Full body warming flow."),
                    Exercise("e30", "Pigeon Pose", "90 seconds each", 40, "Deep hip opener stretch."),
                    Exercise("e31", "Cobra Pose", "60 seconds", 30, "Spinal extension and chest opener.")
                )
            ),
            WorkoutCategory(
                id = "w9",
                title = "High Intensity Gym Shred",
                description = "Maximum calorie burn gym circuit combining weights and cardio.",
                level = "Advanced",
                durationMinutes = 35,
                estimatedCalories = 380,
                imageRes = R.drawable.gymworkout3,
                exercises = listOf(
                    Exercise("e32", "Kettlebell Swings", "4 sets x 15 reps", 110, "Explosive hip hinge movement."),
                    Exercise("e33", "Box Jumps", "4 sets x 10 reps", 100, "Plyometric leg power."),
                    Exercise("e34", "Battle Ropes", "4 sets x 30s", 120, "Upper body cardio blast.")
                )
            ),
            WorkoutCategory(
                id = "w10",
                title = "Outdoor Trail Running",
                description = "Outdoor trail running to build leg strength, balance, and endurance.",
                level = "Intermediate",
                durationMinutes = 40,
                estimatedCalories = 420,
                imageRes = R.drawable.running2,
                exercises = listOf(
                    Exercise("e35", "Uphill Intervals", "6 sets x 1 min", 150, "Glute and calf power hill climbs."),
                    Exercise("e36", "Tempo Trail Run", "20 minutes", 200, "Sustained aerobic conditioning."),
                    Exercise("e37", "Active Recovery Walk", "5 minutes", 50, "Leg flushing recovery walk.")
                )
            )
        )
    }
}
