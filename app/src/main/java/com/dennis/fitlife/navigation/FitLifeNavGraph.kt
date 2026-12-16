package com.dennis.fitlife.navigation

import androidx.compose.runtime.Composable
import com.dennis.fitlife.ui.screens.activity.ActiveWorkoutScreen
import com.dennis.fitlife.ui.screens.splash.SplashScreen
import com.dennis.fitlife.ui.screens.onboarding.OnboardingScreen
import com.dennis.fitlife.ui.screens.login.LoginScreen
import com.dennis.fitlife.ui.screens.registration.RegistrationScreen
import com.dennis.fitlife.ui.screens.home.HomeScreen
import com.dennis.fitlife.ui.screens.workout.WorkoutScreen
import com.dennis.fitlife.ui.screens.workoutdetails.WorkoutDetailsScreen
import com.dennis.fitlife.ui.screens.activity.ActivityScreen
import com.dennis.fitlife.ui.screens.analysis.WorkoutAnalysisScreen
import com.dennis.fitlife.ui.screens.calendar.WorkoutCalendarScreen
import com.dennis.fitlife.ui.screens.calories.CaloriesScreen
import com.dennis.fitlife.ui.screens.water.WaterScreen
import com.dennis.fitlife.ui.screens.progress.ProgressScreen
import com.dennis.fitlife.ui.screens.profile.ProfileScreen
import com.dennis.fitlife.ui.screens.settings.SettingsScreen
import com.dennis.fitlife.ui.screens.report.FitnessReportScreen
import com.dennis.fitlife.ui.screens.tracker.DailyTrackerScreen
import com.dennis.fitlife.viewmodel.AppScreen
import com.dennis.fitlife.viewmodel.FitLifeViewModel

@Composable
fun FitLifeNavGraph(viewModel: FitLifeViewModel) {
    when (viewModel.currentScreen) {
        AppScreen.SPLASH -> SplashScreen(viewModel)
        AppScreen.ONBOARDING -> OnboardingScreen(viewModel)
        AppScreen.LOGIN -> LoginScreen(viewModel)
        AppScreen.REGISTRATION, AppScreen.REGISTER -> RegistrationScreen(viewModel)
        AppScreen.HOME -> HomeScreen(viewModel)
        AppScreen.WORKOUT, AppScreen.WORKOUTS -> WorkoutScreen(viewModel)
        AppScreen.WORKOUT_DETAIL, AppScreen.WORKOUT_DETAILS -> WorkoutDetailsScreen(viewModel)
        AppScreen.ACTIVE_WORKOUT -> ActiveWorkoutScreen(viewModel)
        AppScreen.ACTIVITY -> ActivityScreen(viewModel)
        AppScreen.CALORIES -> CaloriesScreen(viewModel)
        AppScreen.WATER -> WaterScreen(viewModel)
        AppScreen.PROGRESS -> ProgressScreen(viewModel)
        AppScreen.PROFILE -> ProfileScreen(viewModel)
        AppScreen.SETTINGS -> SettingsScreen(viewModel)
        AppScreen.DAILY_TRACKER -> DailyTrackerScreen(viewModel)
        AppScreen.WORKOUT_ANALYSIS -> WorkoutAnalysisScreen(viewModel)
        AppScreen.FITNESS_REPORT -> FitnessReportScreen(viewModel)
        AppScreen.WORKOUT_CALENDAR -> WorkoutCalendarScreen(viewModel)
    }
}
