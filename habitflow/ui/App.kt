package com.example.habitflow.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun App(vm: MainVm) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tabs = listOf(
        NavTab("home", "Сегодня", Icons.Filled.Home),
        NavTab("stats", "Статистика", Icons.Filled.DateRange),
        NavTab("awards", "Награды", Icons.Filled.Star),
        NavTab("profile", "Профиль", Icons.Filled.Person)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (route in tabs.map { it.route }) {
                NavigationBar {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = route == t.route,
                            onClick = {
                                nav.navigate(t.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(t.icon, contentDescription = t.label) },
                            label = { Text(t.label) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (route == "home") {
                FloatingActionButton(onClick = { nav.navigate("edit/-1") }) {
                    Icon(Icons.Filled.Add, contentDescription = "Добавить привычку")
                }
            }
        }
    ) { pad ->
        NavHost(nav, startDestination = "splash", modifier = Modifier.padding(pad)) {
            composable("splash") {
                SplashScreen {
                    val dest = when {
                        !vm.onboarded -> "onboarding"
                        !vm.loggedIn.value -> "login"
                        else -> "home"
                    }
                    nav.navigate(dest) { popUpTo("splash") { inclusive = true } }
                }
            }
            composable("onboarding") {
                OnboardingScreen {
                    vm.finishOnboarding()
                    nav.navigate("login") { popUpTo("onboarding") { inclusive = true } }
                }
            }
            composable("login") {
                LoginScreen(
                    vm,
                    onSuccess = { nav.navigate("home") { popUpTo("login") { inclusive = true } } },
                    onRegister = { nav.navigate("register") }
                )
            }
            composable("register") {
                RegisterScreen(
                    vm,
                    onSuccess = { nav.navigate("home") { popUpTo("login") { inclusive = true } } },
                    onBack = { nav.popBackStack() }
                )
            }
            composable("home") {
                HomeScreen(vm, onOpen = { nav.navigate("detail/$it") }, onAdd = { nav.navigate("edit/-1") })
            }
            composable("stats") { StatsScreen(vm) }
            composable("awards") { AwardsScreen(vm) }
            composable("profile") {
                ProfileScreen(
                    vm,
                    onSettings = { nav.navigate("settings") },
                    onLogout = {
                        vm.logout()
                        nav.navigate("login") { popUpTo("home") { inclusive = true } }
                    }
                )
            }
            composable("settings") { SettingsScreen(vm) { nav.popBackStack() } }
            composable("edit/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                EditScreen(
                    vm,
                    id = e.arguments?.getLong("id") ?: -1L,
                    onBack = { nav.popBackStack() },
                    onDeleted = { nav.popBackStack("home", false) }
                )
            }
            composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                DetailScreen(
                    vm,
                    id = e.arguments?.getLong("id") ?: -1L,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate("edit/$it") }
                )
            }
        }
    }
}
