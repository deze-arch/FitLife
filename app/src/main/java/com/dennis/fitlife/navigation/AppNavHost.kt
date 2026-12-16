package com.dennis.fitlife.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dennis.fitlife.ui.screens.activity.ActiveWorkoutScreen
import com.dennis.fitlife.ui.screens.activity.ActivityScreen
import com.dennis.fitlife.ui.screens.analysis.WorkoutAnalysisScreen
import com.dennis.fitlife.ui.screens.calendar.WorkoutCalendarScreen
import com.dennis.fitlife.ui.screens.calories.CaloriesScreen
import com.dennis.fitlife.ui.screens.home.HomeScreen
import com.dennis.fitlife.ui.screens.login.LoginScreen
import com.dennis.fitlife.ui.screens.onboarding.OnboardingScreen
import com.dennis.fitlife.ui.screens.profile.ProfileScreen
import com.dennis.fitlife.ui.screens.progress.ProgressScreen
import com.dennis.fitlife.ui.screens.registration.RegistrationScreen
import com.dennis.fitlife.ui.screens.report.FitnessReportScreen
import com.dennis.fitlife.ui.screens.settings.SettingsScreen
import com.dennis.fitlife.ui.screens.splash.SplashScreen
import com.dennis.fitlife.ui.screens.tracker.DailyTrackerScreen
import com.dennis.fitlife.ui.screens.water.WaterScreen
import com.dennis.fitlife.ui.screens.workout.WorkoutScreen
import com.dennis.fitlife.ui.screens.workoutdetails.WorkoutDetailsScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel

@Composable
fun AppNavHost(
    viewModel: FitLifeViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Route.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Route.Splash.route) {
            SplashScreen(viewModel = viewModel)
        }
        composable(Route.Onboarding.route) {
            OnboardingScreen(viewModel = viewModel)
        }
        composable(Route.Login.route) {
            LoginScreen(viewModel = viewModel)
        }
        composable(Route.Registration.route) {
            RegistrationScreen(viewModel = viewModel)
        }
        composable(Route.Home.route) {
            HomeScreen(viewModel = viewModel)
        }
        composable(Route.Workout.route) {
            WorkoutScreen(viewModel = viewModel)
        }
        composable(Route.WorkoutDetails.route) {
            WorkoutDetailsScreen(viewModel = viewModel)
        }
        composable(Route.ActiveWorkout.route) {
            ActiveWorkoutScreen(viewModel = viewModel)
        }
        composable(Route.Activity.route) {
            ActivityScreen(viewModel = viewModel)
        }
        composable(Route.Calories.route) {
            CaloriesScreen(viewModel = viewModel)
        }
        composable(Route.Water.route) {
            WaterScreen(viewModel = viewModel)
        }
        composable(Route.Progress.route) {
            ProgressScreen(viewModel = viewModel)
        }
        composable(Route.Profile.route) {
            ProfileScreen(viewModel = viewModel)
        }
        composable(Route.Settings.route) {
            SettingsScreen(viewModel = viewModel)
        }
        composable(Route.DailyTracker.route) {
            DailyTrackerScreen(viewModel = viewModel)
        }
        composable(Route.WorkoutAnalysis.route) {
            WorkoutAnalysisScreen(viewModel = viewModel)
        }
        composable(Route.FitnessReport.route) {
            FitnessReportScreen(viewModel = viewModel)
        }
        composable(Route.WorkoutCalendar.route) {
            WorkoutCalendarScreen(viewModel = viewModel)
        }
    }
}
