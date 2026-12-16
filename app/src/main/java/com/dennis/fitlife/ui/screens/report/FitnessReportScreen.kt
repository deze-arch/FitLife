package com.dennis.fitlife.ui.screens.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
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
fun FitnessReportScreen(viewModel: FitLifeViewModel) {
    val stats = viewModel.activityStats
    val user = viewModel.currentUser
    val logs = viewModel.dailyWorkoutLogs
    val scrollState = rememberScrollState()

    val stepsAchieved = stats.steps >= user.dailyStepGoal
    val waterAchieved = stats.waterIntakeMl >= user.dailyWaterGoalMl
    val activeAchieved = stats.activeMinutes >= 30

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
            Text(text = "Daily Fitness Report", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Report Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Assignment, contentDescription = null, tint = Color(0xFF43E97B))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "End of Day Summary", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "Great job staying active today! Here is your complete performance breakdown and goal evaluation.", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ReportStatItem("Total Calories", "${stats.caloriesBurned} kcal", Color(0xFFFF8E53))
                    ReportStatItem("Active Time", "${stats.activeMinutes} mins", Color(0xFF43E97B))
                    ReportStatItem("Exercises", "${logs.size} logged", Color(0xFF6C63FF))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Goals Achieved vs Missed
        Text(text = "Goals Evaluation", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = "Status of your daily fitness targets", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                GoalStatusRow("Daily Step Goal (${user.dailyStepGoal} steps)", stepsAchieved)
                GoalStatusRow("Water Intake Goal (${user.dailyWaterGoalMl} ml)", waterAchieved)
                GoalStatusRow("Active Minutes Goal (30 mins)", activeAchieved)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Recommendations for Next Workout
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "💡 Recommendations For Your Next Workout", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF43E97B))
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "• Focus on core stability and stretching tomorrow to aid muscle recovery.", fontSize = 13.sp, color = Color.LightGray)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "• Increase your daily water intake by 500ml to maintain optimal hydration levels.", fontSize = 13.sp, color = Color.LightGray)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "• Maintain your 5-day workout streak with an Upper Body Strength or Yoga flow.", fontSize = 13.sp, color = Color.LightGray)
            }
        }
    }
}

@Composable
fun ReportStatItem(label: String, value: String, color: Color) {
    Column {
        Text(text = label, fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun GoalStatusRow(goalTitle: String, achieved: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = goalTitle, fontSize = 14.sp, color = Color.White)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (achieved) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = if (achieved) Color(0xFF43E97B) else Color(0xFFFF5252),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (achieved) "Achieved" else "Missed",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (achieved) Color(0xFF43E97B) else Color(0xFFFF5252)
            )
        }
    }
}
