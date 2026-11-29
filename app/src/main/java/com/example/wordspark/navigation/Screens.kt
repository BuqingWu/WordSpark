package com.example.wordspark.navigation

/**
 * Sealed class defining navigation routes for the four core screens of WordSpark.
 */
sealed class Screens(val route: String, val label: String) {
    data object Landing : Screens("landing", "Home")
    data object Activity : Screens("activity", "Practice")
    data object Statistics : Screens("statistics", "Stats")
    data object Settings : Screens("settings", "Settings")
}