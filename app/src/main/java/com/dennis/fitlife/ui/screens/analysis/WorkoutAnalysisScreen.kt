package com.dennis.fitlife.ui.screens.analysis

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dennis.fitlife.viewmodel.AppScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel

@Composable
fun WorkoutAnalysisScreen(viewModel: FitLifeViewModel) {
    val logs = viewModel.dailyWorkoutLogs
    val stats = viewModel.activityStats
    val scrollState = rememberScrollState()

    val totalSets = logs.sumOf { it.sets }
    val totalReps = logs.sumOf { it.reps }
    val totalWorkoutMins = logs.sumOf { it.durationMinutes } + stats.activeMinutes
    val totalCalories = logs.sumOf { it.caloriesBurned } + stats.caloriesBurned

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121219))
            .verticalScroll(scrollState)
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
            Text(text = "Workout Analysis", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Overview Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Analytics, contentDescription = null, tint = Color(0xFF6C63FF))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "Today's Performance Overview", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    AnalysisMetricBox("Exercises", "${logs.size}", Color(0xFF6C63FF))
                    AnalysisMetricBox("Total Sets", "$totalSets", Color(0xFF4FACFE))
                    AnalysisMetricBox("Total Reps", "$totalReps", Color(0xFF43E97B))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    AnalysisMetricBox("Workout Time", "${totalWorkoutMins}m", Color(0xFFFF8E53))
                    AnalysisMetricBox("Calories", "$totalCalories", Color(0xFFFF6B6B))
                    AnalysisMetricBox("Consistency", "94%", Color(0xFF43E97B))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Weekly & Monthly Statistics Section
        Text(text = "Weekly & Monthly Statistics", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = "Comparative exercise consistency and improvement metrics", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                StatProgressBar("Weekly Goal Progress (4h / 5h)", 0.8f, Color(0xFF6C63FF))
                Spacer(modifier = Modifier.height(16.dp))
                StatProgressBar("Monthly Calorie Target (12k / 15k kcal)", 0.8f, Color(0xFFFF8E53))
                Spacer(modifier = Modifier.height(16.dp))
                StatProgressBar("Exercise Consistency Rate", 0.94f, Color(0xFF43E97B))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Improvements compared to previous days
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Improvements & Insights", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "🚀 You burned 18% more calories today compared to your daily 7-day average.", fontSize = 13.sp, color = Color.LightGray)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "🔥 Workout duration increased by 12 minutes over yesterday's session.", fontSize = 13.sp, color = Color.LightGray)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "⭐ Exercise consistency streak is at 5 consecutive days!", fontSize = 13.sp, color = Color.LightGray)
            }
        }
    }
}

@Composable
fun AnalysisMetricBox(label: String, value: String, color: Color) {
    Card(
        modifier = Modifier.width(105.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121219))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun StatProgressBar(title: String, progress: Float, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = title, fontSize = 13.sp, color = Color.White)
            Text(text = "${(progress * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = color,
            trackColor = Color(0xFF2D2D44)
        )
    }
}
