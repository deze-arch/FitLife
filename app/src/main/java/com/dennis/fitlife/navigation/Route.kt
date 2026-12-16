package com.dennis.fitlife.navigation

sealed class Route(val route: String) {
    object Splash : Route("splash")
    object Onboarding : Route("onboarding")
    object Login : Route("login")
    object Registration : Route("registration")
    object Home : Route("home")
    object Workout : Route("workout")
    object WorkoutDetails : Route("workout_details")
    object ActiveWorkout : Route("active_workout")
    object Activity : Route("activity")
    object Calories : Route("calories")
    object Water : Route("water")
    object Progress : Route("progress")
    object Profile : Route("profile")
    object Settings : Route("settings")
    object DailyTracker : Route("daily_tracker")
    object WorkoutAnalysis : Route("workout_analysis")
    object FitnessReport : Route("fitness_report")
    object WorkoutCalendar : Route("workout_calendar")
}
