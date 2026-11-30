package com.example.wordspark.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.wordspark.viewmodel.WordViewModel
import com.example.wordspark.views.ActivityScreen
import com.example.wordspark.views.LandingScreen
import com.example.wordspark.views.SettingsScreen
import com.example.wordspark.views.StatisticsScreen
import org.koin.androidx.compose.koinViewModel

private data class NavDestinationItem(
    val screen: Screens,
    val icon: ImageVector,
    val contentDescription: String
)

/**
 * Root navigation graph connecting the four core screens with a Material 3 Scaffold.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: WordViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val destinations = listOf(
        NavDestinationItem(
            screen = Screens.Landing,
            icon = Icons.Default.Home,
            contentDescription = "Navigate to Home Landing Page"
        ),
        NavDestinationItem(
            screen = Screens.Activity,
            icon = Icons.Default.School,
            contentDescription = "Navigate to Vocabulary Practice Activity"
        ),
        NavDestinationItem(
            screen = Screens.Statistics,
            icon = Icons.Default.BarChart,
            contentDescription = "Navigate to User Statistics"
        ),
        NavDestinationItem(
            screen = Screens.Settings,
            icon = Icons.Default.Settings,
            contentDescription = "Navigate to Settings and Privacy"
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "WordSpark",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                destinations.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == item.screen.route
                    } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.contentDescription
                            )
                        },
                        label = {
                            Text(text = item.screen.label)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screens.Landing.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screens.Landing.route) {
                LandingScreen(
                    uiState = uiState,
                    onStartPractice = {
                        navController.navigate(Screens.Activity.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToStats = {
                        navController.navigate(Screens.Statistics.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screens.Settings.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screens.Activity.route) {
                ActivityScreen(
                    uiState = uiState,
                    onSelectOption = viewModel::selectQuizOption,
                    onSubmitAnswer = viewModel::submitQuizAnswer,
                    onNextWord = viewModel::nextWord,
                    onLookupWord = { word ->
                        val level = if (uiState.selectedDifficulty == "All") "Easy" else uiState.selectedDifficulty
                        viewModel.lookupAndAddWord(word, level)
                    }
                )
            }

            composable(Screens.Statistics.route) {
                StatisticsScreen(
                    uiState = uiState,
                    onPracticeWeakWords = {
                        navController.navigate(Screens.Activity.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screens.Settings.route) {
                SettingsScreen(
                    uiState = uiState,
                    onSelectDifficulty = viewModel::selectDifficulty,
                    onToggleLargeText = viewModel::toggleLargeText,
                    onToggleTextOnlyMode = viewModel::toggleTextOnlyMode,
                    onClearAllRecords = viewModel::clearAllRecords
                )
            }
        }
    }
}