package com.dennis.fitlife.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.dennis.fitlife.viewmodel.AppScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel

@Composable
fun FitLifeBottomBar(viewModel: FitLifeViewModel) {
    val currentScreen = viewModel.currentScreen

    // Only show bottom bar on main tab screens
    if (currentScreen != AppScreen.HOME && currentScreen != AppScreen.WORKOUTS && currentScreen != AppScreen.WORKOUT && currentScreen != AppScreen.PROGRESS && currentScreen != AppScreen.PROFILE) {
        return
    }

    NavigationBar(
        containerColor = Color(0xFF1E1E2C),
        contentColor = Color.White
    ) {
        NavigationBarItem(
            selected = currentScreen == AppScreen.HOME,
            onClick = { viewModel.navigateTo(AppScreen.HOME) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF6C63FF),
                selectedTextColor = Color(0xFF6C63FF),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color(0xFF2D2D44)
            )
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.WORKOUTS,
            onClick = { viewModel.navigateTo(AppScreen.WORKOUTS) },
            icon = { Icon(Icons.Default.FitnessCenter, contentDescription = "Workouts") },
            label = { Text("Workouts") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF6C63FF),
                selectedTextColor = Color(0xFF6C63FF),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color(0xFF2D2D44)
            )
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.PROGRESS,
            onClick = { viewModel.navigateTo(AppScreen.PROGRESS) },
            icon = { Icon(Icons.Default.ShowChart, contentDescription = "Progress") },
            label = { Text("Progress") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF6C63FF),
                selectedTextColor = Color(0xFF6C63FF),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color(0xFF2D2D44)
            )
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.PROFILE,
            onClick = { viewModel.navigateTo(AppScreen.PROFILE) },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF6C63FF),
                selectedTextColor = Color(0xFF6C63FF),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color(0xFF2D2D44)
            )
        )
    }
}
