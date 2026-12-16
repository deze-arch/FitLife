package com.dennis.fitlife.ui.screens.tracker

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dennis.fitlife.viewmodel.AppScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel

@Composable
fun DailyTrackerScreen(viewModel: FitLifeViewModel) {
    val context = LocalContext.current
    var exerciseType by remember { mutableStateOf("Push-ups") }
    var setsInput by remember { mutableStateOf("3") }
    var repsInput by remember { mutableStateOf("12") }
    var durationInput by remember { mutableStateOf("15") }
    var caloriesInput by remember { mutableStateOf("120") }
    var startTimeInput by remember { mutableStateOf("08:00 AM") }
    var endTimeInput by remember { mutableStateOf("08:15 AM") }

    val exerciseOptions = listOf("Push-ups", "Squats", "Running", "Walking", "Planks", "Cycling", "Dumbbell Curls", "Yoga", "Burpees")
    var expanded by remember { mutableStateOf(false) }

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
            IconButton(onClick = { viewModel.navigateTo(AppScreen.HOME) }) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Daily Workout Tracker", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Record Exercise", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Exercise Type Dropdown Menu / Selector
                        OutlinedTextField(
                            value = exerciseType,
                            onValueChange = { exerciseType = it },
                            label = { Text("Exercise Type", color = Color.Gray) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6C63FF),
                                unfocusedBorderColor = Color(0xFF2D2D44),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = setsInput,
                                onValueChange = { setsInput = it },
                                label = { Text("Sets", color = Color.Gray) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF6C63FF), unfocusedBorderColor = Color(0xFF2D2D44), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )
                            OutlinedTextField(
                                value = repsInput,
                                onValueChange = { repsInput = it },
                                label = { Text("Reps", color = Color.Gray) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF6C63FF), unfocusedBorderColor = Color(0xFF2D2D44), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = durationInput,
                                onValueChange = { durationInput = it },
                                label = { Text("Duration (mins)", color = Color.Gray) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF6C63FF), unfocusedBorderColor = Color(0xFF2D2D44), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )
                            OutlinedTextField(
                                value = caloriesInput,
                                onValueChange = { caloriesInput = it },
                                label = { Text("Calories (kcal)", color = Color.Gray) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF6C63FF), unfocusedBorderColor = Color(0xFF2D2D44), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = startTimeInput,
                                onValueChange = { startTimeInput = it },
                                label = { Text("Start Time", color = Color.Gray) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF6C63FF), unfocusedBorderColor = Color(0xFF2D2D44), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )
                            OutlinedTextField(
                                value = endTimeInput,
                                onValueChange = { endTimeInput = it },
                                label = { Text("End Time", color = Color.Gray) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF6C63FF), unfocusedBorderColor = Color(0xFF2D2D44), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                val sets = setsInput.toIntOrNull() ?: 3
                                val reps = repsInput.toIntOrNull() ?: 10
                                val duration = durationInput.toIntOrNull() ?: 15
                                val cals = caloriesInput.toIntOrNull() ?: 100

                                viewModel.logDailyWorkout(
                                    exerciseType = exerciseType,
                                    sets = sets,
                                    reps = reps,
                                    durationMinutes = duration,
                                    calories = cals,
                                    startTime = startTimeInput,
                                    endTime = endTimeInput,
                                    dateString = "Today"
                                )
                                Toast.makeText(context, "Workout logged successfully!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C63FF))
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Save Workout Record", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            item {
                Text(text = "Today's Logged Exercises (${viewModel.dailyWorkoutLogs.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 8.dp))
            }

            items(viewModel.dailyWorkoutLogs) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = log.exerciseType, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "${log.sets} Sets • ${log.reps} Reps • ${log.durationMinutes} mins • ${log.startTime} - ${log.endTime}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Text(text = "+${log.caloriesBurned} kcal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF8E53))
                    }
                }
            }
        }
    }
}
