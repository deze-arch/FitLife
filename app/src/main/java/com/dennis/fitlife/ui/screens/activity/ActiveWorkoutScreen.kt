package com.dennis.fitlife.ui.screens.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dennis.fitlife.data.model.Exercise
import com.dennis.fitlife.data.model.WorkoutCategory
import com.dennis.fitlife.ui.theme.FitLifeTheme
import com.dennis.fitlife.viewmodel.AppScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel
import java.util.Locale

@Composable
fun ActiveWorkoutScreen(viewModel: FitLifeViewModel) {
    ActiveWorkoutContent(
        workout = viewModel.activeWorkout,
        timerSeconds = viewModel.workoutTimerSeconds,
        onExit = { viewModel.navigateTo(AppScreen.HOME) },
        onToggleExercise = { viewModel.toggleExerciseCompletion(it) },
        onFinishWorkout = { viewModel.finishWorkout() }
    )
}

@Composable
fun ActiveWorkoutContent(
    workout: WorkoutCategory?,
    timerSeconds: Int,
    onExit: () -> Unit,
    onToggleExercise: (String) -> Unit,
    onFinishWorkout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121219))
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Active Session",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    text = workout?.title ?: "Workout",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            IconButton(onClick = onExit) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Exit", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Timer Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = "Timer",
                    tint = Color(0xFF6C63FF),
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                val minutes = timerSeconds / 60
                val seconds = timerSeconds % 60
                val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                Text(
                    text = timeFormatted,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${workout?.estimatedCalories ?: 0} Estimated Calories",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFFF8E53)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Tap exercises as you complete them:",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Exercise Checklist
        if (workout != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(workout.exercises) { exercise ->
                    ActiveExerciseRow(
                        exercise = exercise,
                        onToggle = { onToggleExercise(exercise.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onFinishWorkout,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43E97B))
        ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Finish Workout", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

@Composable
fun ActiveExerciseRow(exercise: Exercise, onToggle: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (exercise.isCompleted) Color(0xFF232D31) else Color(0xFF1E1E2C)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        if (exercise.isCompleted) Color(0xFF43E97B) else Color(0xFF2D2D44),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (exercise.isCompleted) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Done", tint = Color.Black, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (exercise.isCompleted) Color(0xFF43E97B) else Color.White
                )
                Text(
                    text = exercise.durationOrReps,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121219)
@Composable
fun ActiveWorkoutScreenPreview() {
    FitLifeTheme {
        ActiveWorkoutContent(
            workout = WorkoutCategory(
                id = "w1",
                title = "Full Body Fat Burn",
                description = "High intensity interval training.",
                level = "Intermediate",
                durationMinutes = 30,
                estimatedCalories = 320,
                exercises = listOf(
                    Exercise("e1", "Jumping Jacks", "45 seconds", 50, "Warm up.", isCompleted = true),
                    Exercise("e2", "Burpees", "3 sets x 10 reps", 80, "Explosive movement.", isCompleted = false)
                )
            ),
            timerSeconds = 125,
            onExit = {},
            onToggleExercise = {},
            onFinishWorkout = {}
        )
    }
}
