@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.workoutlog.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val JOURNAL = "journal"
    const val PROGRESS = "progress"
    const val EXERCISES = "exercises"
    const val SETTINGS = "settings"
    const val NEW = "new"
    const val DETAIL = "detail/{id}"

    fun detail(id: Long) = "detail/$id"
}

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.JOURNAL, "Дневник", Icons.Default.DateRange),
    BottomItem(Routes.PROGRESS, "Прогресс", Icons.Default.Star),
    BottomItem(Routes.EXERCISES, "Упражнения", Icons.AutoMirrored.Filled.List),
    BottomItem(Routes.SETTINGS, "Настройки", Icons.Default.Settings)
)

@Composable
fun WorkoutApp(vm: WorkoutVm) {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val data by vm.data.collectAsState()
    val theme by vm.theme.collectAsState()

    LaunchedEffect(Unit) {
        vm.messages.collect { snackbar.showSnackbar(it) }
    }

    val backStack by nav.currentBackStackEntryAsState()
    val destination = backStack?.destination
    val showBar = destination?.route in bottomItems.map { it.route }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbar,
                modifier = if (showBar) Modifier else Modifier.navigationBarsPadding()
            )
        },
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = destination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                nav.navigate(item.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.JOURNAL,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.JOURNAL) {
                JournalScreen(
                    data = data,
                    onNew = {
                        vm.resetForm()
                        nav.navigate(Routes.NEW)
                    },
                    onOpen = { id -> nav.navigate(Routes.detail(id)) }
                )
            }
            composable(Routes.PROGRESS) {
                ProgressScreen(data = data)
            }
            composable(Routes.EXERCISES) {
                ExercisesScreen(data = data, vm = vm)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    theme = theme,
                    workoutsCount = data.workouts.size,
                    onTheme = vm::setTheme,
                    onDeleteAll = vm::deleteAllWorkouts
                )
            }
            composable(Routes.NEW) {
                NewWorkoutScreen(
                    vm = vm,
                    data = data,
                    onBack = { nav.popBackStack() }
                )
            }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                DetailScreen(
                    data = data,
                    workoutId = id,
                    onBack = { nav.popBackStack() },
                    onDelete = {
                        vm.deleteWorkout(id)
                        nav.popBackStack()
                    }
                )
            }
        }
    }
}
