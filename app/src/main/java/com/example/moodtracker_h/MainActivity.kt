package com.example.moodtracker_h

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moodtracker_h.data.MoodDatabase
import com.example.moodtracker_h.ui.screens.DetailScreen
import com.example.moodtracker_h.ui.screens.MainScreen
import com.example.moodtracker_h.ui.screens.WeeklyReportScreen
import com.example.moodtracker_h.ui.theme.MoodTrackerTheme
import com.example.moodtracker_h.ui.viewmodel.MoodViewModel
import com.example.moodtracker_h.ui.viewmodel.MoodViewModelFactory

class MainActivity : ComponentActivity() {
    private val database by lazy { MoodDatabase.getDatabase(this) }
    private val viewModel by viewModels<MoodViewModel> {
        MoodViewModelFactory(database.moodDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoodTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "main"
                    ) {
                        composable("main") {
                            MainScreen(
                                viewModel = viewModel,
                                onEntryClick = { entry ->
                                    navController.navigate("detail/${entry.id}")
                                },
                                onWeeklyReportClick = {
                                    navController.navigate("weeklyReport")
                                }
                            )
                        }
                        composable(
                            "detail/{entryId}",
                            enterTransition = {
                                slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = tween(700)
                                )
                            },
                            exitTransition = {
                                slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = tween(700)
                                )
                            },
                            popEnterTransition = {
                                slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = tween(700)
                                )
                            },
                            popExitTransition = {
                                slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = tween(700)
                                )
                            }
                        ) { backStackEntry ->
                            val entryId = backStackEntry.arguments?.getString("entryId")?.toLongOrNull()
                            val moodEntries by viewModel.moodEntries.collectAsState()
                            val entry = moodEntries.find { it.id == entryId }
                            if (entry != null) {
                                DetailScreen(
                                    entry = entry,
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }
                        composable(
                            "weeklyReport",
                            enterTransition = {
                                slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Up,
                                    animationSpec = tween(700)
                                )
                            },
                            exitTransition = {
                                slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Down,
                                    animationSpec = tween(700)
                                )
                            }
                        ) {
                            WeeklyReportScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
