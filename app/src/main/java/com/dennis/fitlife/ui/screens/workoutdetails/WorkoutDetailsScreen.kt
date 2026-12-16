package com.dennis.fitlife.ui.screens.workoutdetails

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dennis.fitlife.R
import com.dennis.fitlife.data.model.Exercise
import com.dennis.fitlife.data.model.WorkoutCategory
import com.dennis.fitlife.ui.theme.FitLifeTheme
import com.dennis.fitlife.viewmodel.AppScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel

@Composable
fun WorkoutDetailsScreen(viewModel: FitLifeViewModel) {
    val category = viewModel.selectedCategory
    WorkoutDetailsContent(
        category = category,
        onBack = { viewModel.navigateTo(AppScreen.WORKOUT) },
        onStartWorkout = { cat -> viewModel.startWorkout(cat) }
    )
}

@Composable
fun WorkoutDetailsContent(
    category: WorkoutCategory?,
    onBack: () -> Unit,
    onStartWorkout: (WorkoutCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121219))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Workout Details", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (category != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                        AsyncImage(
                            model = category.imageRes,
                            contentDescription = category.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xFF1E1E2C))
                                    )
                                )
                        )
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = category.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = category.description, fontSize = 13.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "⏱️ ${category.durationMinutes} Mins", fontSize = 13.sp, color = Color(0xFF4FACFE))
                            Text(text = "🔥 ${category.estimatedCalories} Kcal", fontSize = 13.sp, color = Color(0xFFFF8E53))
                            Text(text = "⚡ ${category.level}", fontSize = 13.sp, color = Color(0xFF43E97B))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(text = "Exercises (${category.exercises.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(category.exercises) { exercise ->
                    ExerciseDetailRow(exercise = exercise)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onStartWorkout(category) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C63FF))
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Start Workout Session", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun ExerciseDetailRow(exercise: Exercise) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = exercise.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = exercise.description, fontSize = 12.sp, color = Color.Gray)
            }
            Text(text = exercise.durationOrReps, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF6C63FF))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121219)
@Composable
fun WorkoutDetailsScreenPreview() {
    FitLifeTheme {
        WorkoutDetailsContent(
            category = WorkoutCategory(
                id = "w1",
                title = "Full Body Fat Burn",
                description = "High intensity interval training to shred fat and boost endurance.",
                level = "Intermediate",
                durationMinutes = 30,
                estimatedCalories = 320,
                imageRes = R.drawable.gym_workout1,
                exercises = listOf(
                    Exercise("e1", "Jumping Jacks", "45 seconds", 50, "Full body warm up movement."),
                    Exercise("e2", "Burpees", "3 sets x 10 reps", 80, "Explosive full body exercise.")
                )
            ),
            onBack = {},
            onStartWorkout = {}
        )
    }
}
