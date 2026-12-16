package com.dennis.fitlife.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dennis.fitlife.R
import com.dennis.fitlife.data.model.ActivityStats
import com.dennis.fitlife.data.model.User
import com.dennis.fitlife.data.model.WorkoutCategory
import com.dennis.fitlife.ui.theme.FitLifeTheme
import com.dennis.fitlife.viewmodel.AppScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel

@Composable
fun HomeScreen(viewModel: FitLifeViewModel) {
    HomeScreenContent(
        user = viewModel.currentUser,
        stats = viewModel.activityStats,
        workouts = viewModel.workoutCategories,
        onNavigate = { viewModel.navigateTo(it) },
        onSelectWorkout = { viewModel.selectCategory(it) },
        onAddSteps = { viewModel.addSteps(it) },
        onAddWater = { viewModel.incrementWater(it) }
    )
}

@Composable
fun HomeScreenContent(
    user: User,
    stats: ActivityStats,
    workouts: List<WorkoutCategory>,
    onNavigate: (AppScreen) -> Unit,
    onSelectWorkout: (WorkoutCategory) -> Unit,
    onAddSteps: (Int) -> Unit,
    onAddWater: (Int) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121219))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Welcome back,", fontSize = 13.sp, color = Color.Gray)
                Text(text = user.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Row(
                modifier = Modifier
                    .background(Color(0xFF2D2D44), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.LocalFireDepartment, contentDescription = "Streak", tint = Color(0xFFFF6B6B), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "${user.streakDays} Days", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Home Fitness Banner Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = R.drawable.fitnessbanner1,
                    contentDescription = "Fitness Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.85f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column(modifier = Modifier.width(220.dp)) {
                        Text(text = "PRACTICE MAKES PERFECT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF43E97B))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "Achieve Your Dream Fitness", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { onNavigate(AppScreen.WORKOUTS) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C63FF)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(text = "Explore Plans", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick navigation shortcuts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ShortcutCard(title = "Activity", icon = Icons.Default.DirectionsRun, color = Color(0xFF6C63FF)) {
                onNavigate(AppScreen.ACTIVITY)
            }
            ShortcutCard(title = "Calories", icon = Icons.Default.Whatshot, color = Color(0xFFFF8E53)) {
                onNavigate(AppScreen.CALORIES)
            }
            ShortcutCard(title = "Water", icon = Icons.Default.LocalDrink, color = Color(0xFF4FACFE)) {
                onNavigate(AppScreen.WATER)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Today's Activity Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Today's Summary", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ActivityMetricItem(Icons.Default.DirectionsRun, "Steps", "${stats.steps}", "/${user.dailyStepGoal}", Color(0xFF6C63FF)) { onAddSteps(1000) }
                    ActivityMetricItem(Icons.Default.Whatshot, "Calories", "${stats.caloriesBurned}", "kcal", Color(0xFFFF8E53), null)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ActivityMetricItem(Icons.Default.LocalDrink, "Water", "${stats.waterIntakeMl}ml", "/${user.dailyWaterGoalMl}ml", Color(0xFF4FACFE)) { onAddWater(250) }
                    ActivityMetricItem(Icons.Default.Timer, "Active", "${stats.activeMinutes}", "mins", Color(0xFF43E97B), null)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Advanced Fitness Tools Section (Tracker, Analysis, Report, Calendar)
        Text(text = "Advanced Fitness Tools", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeatureActionCard(title = "Tracker", subtitle = "Log Exercises", icon = Icons.Default.Add, color = Color(0xFF6C63FF), modifier = Modifier.weight(1f)) {
                onNavigate(AppScreen.DAILY_TRACKER)
            }
            FeatureActionCard(title = "Analysis", subtitle = "View Charts", icon = Icons.Default.Analytics, color = Color(0xFFFF8E53), modifier = Modifier.weight(1f)) {
                onNavigate(AppScreen.WORKOUT_ANALYSIS)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeatureActionCard(title = "Report", subtitle = "Daily Summary", icon = Icons.Default.Assignment, color = Color(0xFF43E97B), modifier = Modifier.weight(1f)) {
                onNavigate(AppScreen.FITNESS_REPORT)
            }
            FeatureActionCard(title = "Calendar", subtitle = "Workout History", icon = Icons.Default.CalendarMonth, color = Color(0xFF4FACFE), modifier = Modifier.weight(1f)) {
                onNavigate(AppScreen.WORKOUT_CALENDAR)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Secondary Fitness Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = R.drawable.fitnessbanner2,
                    contentDescription = "Motivation Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Text(text = "PUSH YOUR LIMITS", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = "Consistency is the key to progress.", fontSize = 12.sp, color = Color.LightGray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Featured Workout Banner
        if (workouts.isNotEmpty()) {
            val featured = workouts[0]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onSelectWorkout(featured)
                        onNavigate(AppScreen.WORKOUT_DETAILS)
                    },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D44))
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                        AsyncImage(
                            model = featured.imageRes,
                            contentDescription = featured.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xFF2D2D44))
                                    )
                                )
                        )
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "FEATURED WORKOUT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6C63FF))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = featured.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "${featured.durationMinutes} mins • ${featured.level} • ${featured.estimatedCalories} kcal", fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onSelectWorkout(featured)
                                onNavigate(AppScreen.WORKOUT_DETAILS)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C63FF)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = "Start Workout", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(70.dp))
    }
}

@Composable
fun ShortcutCard(title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun FeatureActionCard(title: String, subtitle: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
    ) {
        Row(
            modifier = Modifier.padding(10.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(color.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = subtitle, fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun ActivityMetricItem(icon: ImageVector, label: String, value: String, goal: String, color: Color, onAddClick: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .width(160.dp)
            .background(Color(0xFF121219), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(color.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 10.sp, color = Color.Gray)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.width(2.dp))
                Text(text = goal, fontSize = 9.sp, color = Color.Gray)
            }
        }
        if (onAddClick != null) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(color, CircleShape)
                    .clickable { onAddClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121219)
@Composable
fun HomeScreenPreview() {
    FitLifeTheme {
        HomeScreenContent(
            user = User(name = "Dennis Kiprotich", streakDays = 5, dailyStepGoal = 10000, dailyWaterGoalMl = 3000),
            stats = ActivityStats(steps = 7420, caloriesBurned = 540, waterIntakeMl = 2250, activeMinutes = 45),
            workouts = listOf(
                WorkoutCategory(
                    id = "w1",
                    title = "Full Body Fat Burn",
                    description = "High intensity interval training to shred fat.",
                    level = "Intermediate",
                    durationMinutes = 30,
                    estimatedCalories = 320,
                    imageRes = R.drawable.gym_workout1,
                    exercises = emptyList()
                )
            ),
            onNavigate = {},
            onSelectWorkout = {},
            onAddSteps = {},
            onAddWater = {}
        )
    }
}
