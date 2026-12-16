package com.dennis.fitlife.ui.screens.workout

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dennis.fitlife.R
import com.dennis.fitlife.data.model.WorkoutCategory
import com.dennis.fitlife.ui.theme.FitLifeTheme
import com.dennis.fitlife.viewmodel.AppScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel

@Composable
fun WorkoutScreen(viewModel: FitLifeViewModel) {
    WorkoutScreenContent(
        categories = viewModel.workoutCategories,
        onSelectCategory = { category ->
            viewModel.selectCategory(category)
            viewModel.navigateTo(AppScreen.WORKOUT_DETAILS)
        }
    )
}

@Composable
fun WorkoutScreenContent(
    categories: List<WorkoutCategory>,
    onSelectCategory: (WorkoutCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121219))
            .padding(16.dp)
    ) {
        Text(text = "Workout Plans", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = "Choose a routine and reach your goals", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(categories) { category ->
                WorkoutCategoryCard(category = category, onClick = { onSelectCategory(category) })
            }
        }
    }
}

@Composable
fun WorkoutCategoryCard(category: WorkoutCategory, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C))
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = category.imageRes,
                contentDescription = category.title,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = category.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = category.description, fontSize = 12.sp, color = Color.Gray, maxLines = 2)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "⏱️ ${category.durationMinutes}m", fontSize = 11.sp, color = Color(0xFF4FACFE))
                    Text(text = "🔥 ${category.estimatedCalories}kcal", fontSize = 11.sp, color = Color(0xFFFF8E53))
                    Text(text = "⚡ ${category.level}", fontSize = 11.sp, color = Color(0xFF43E97B))
                }
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "View", tint = Color.Gray)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121219)
@Composable
fun WorkoutScreenPreview() {
    FitLifeTheme {
        WorkoutScreenContent(
            categories = listOf(
                WorkoutCategory(
                    id = "w1",
                    title = "Full Body Fat Burn",
                    description = "High intensity interval training to shred fat.",
                    level = "Intermediate",
                    durationMinutes = 30,
                    estimatedCalories = 320,
                    imageRes = R.drawable.gym_workout1,
                    exercises = emptyList()
                ),
                WorkoutCategory(
                    id = "w3",
                    title = "Upper Body Strength",
                    description = "Build chest, shoulders, arms, and back definition.",
                    level = "Advanced",
                    durationMinutes = 40,
                    estimatedCalories = 400,
                    imageRes = R.drawable.weightlifting1,
                    exercises = emptyList()
                )
            ),
            onSelectCategory = {}
        )
    }
}
