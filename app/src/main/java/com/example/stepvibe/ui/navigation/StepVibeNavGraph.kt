package com.example.stepvibe.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.stepvibe.ui.screens.*
import com.example.stepvibe.viewmodel.MainViewModel

sealed class Routes(val route: String) {
    data object Login : Routes("login")
    data object Register : Routes("register")
    data object Dashboard : Routes("dashboard")
    data object Reminders : Routes("reminders")
    data object Badges : Routes("badges")
    data object Reports : Routes("reports")
    data object Profile : Routes("profile")
}

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun StepVibeNavGraph(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomItems = listOf(
        NavItem(Routes.Dashboard.route, "Langkah", Icons.Default.DirectionsWalk),
        NavItem(Routes.Reminders.route, "Jadwal", Icons.Default.Notifications),
        NavItem(Routes.Badges.route, "Lencana", Icons.Default.EmojiEvents),
        NavItem(Routes.Reports.route, "Laporan", Icons.Default.Summarize),
        NavItem(Routes.Profile.route, "Profil", Icons.Default.Person)
    )

    val showBottomBar = uiState.isLoggedIn && currentRoute !in listOf(Routes.Login.route, Routes.Register.route)
    val startDestination = if (uiState.isLoggedIn) Routes.Dashboard.route else Routes.Login.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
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
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.Login.route) {
                LoginScreen(
                    uiState = uiState,
                    onLogin = viewModel::login,
                    onGoRegister = { navController.navigate(Routes.Register.route) },
                    onClearMessage = viewModel::clearMessages
                )
            }
            composable(Routes.Register.route) {
                RegisterScreen(
                    uiState = uiState,
                    onRegister = { nama, email, pass, tinggi, berat ->
                        viewModel.register(nama, email, pass, tinggi, berat) {
                            navController.popBackStack()
                        }
                    },
                    onBackLogin = { navController.popBackStack() },
                    onClearMessage = viewModel::clearMessages
                )
            }
            composable(Routes.Dashboard.route) {
                DashboardScreen(viewModel = viewModel, uiState = uiState)
            }
            composable(Routes.Reminders.route) {
                ReminderScreen(viewModel = viewModel, uiState = uiState)
            }
            composable(Routes.Badges.route) {
                BadgeScreen(viewModel = viewModel, uiState = uiState)
            }
            composable(Routes.Reports.route) {
                ReportScreen(viewModel = viewModel, uiState = uiState)
            }
            composable(Routes.Profile.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    uiState = uiState,
                    onLogout = {
                        viewModel.logout()
                        navController.navigate(Routes.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}