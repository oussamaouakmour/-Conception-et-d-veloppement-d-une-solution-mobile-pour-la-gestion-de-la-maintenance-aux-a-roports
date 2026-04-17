package com.airports.morocco.anomalies.data.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.airports.morocco.anomalies.ui.auth.LoginScreen
import com.airports.morocco.anomalies.ui.dashboard.DashboardScreen
import com.airports.morocco.anomalies.ui.anomalies.AnomaliesListScreen
import com.airports.morocco.anomalies.ui.anomalies.AnomalieDetailScreen
import com.airports.morocco.anomalies.ui.anomalies.AddAnomalieScreen
import com.airports.morocco.anomalies.ui.map.AnomalyMapScreen
import com.airports.morocco.anomalies.ui.technician.TechnicianTasksScreen
import com.airports.morocco.anomalies.ui.profile.ProfileScreen
import com.airports.morocco.anomalies.ui.equipments.EquipmentsScreen
import com.airports.morocco.anomalies.viewmodel.AuthViewModel
import com.airports.morocco.anomalies.viewmodel.AnomalieViewModel
import com.airports.morocco.anomalies.viewmodel.DashboardViewModel
import com.airports.morocco.anomalies.viewmodel.NotificationViewModel

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")
    object AnomaliesList : Screen("anomalies")
    object AnomalieDetail : Screen("anomalie/{anomalieId}") {
        fun createRoute(anomalieId: String) = "anomalie/$anomalieId"
    }
    object AddAnomalie : Screen("add_anomalie")
    object AnomalyMap : Screen("map")
    object TechnicianTasks : Screen("tasks")
    object Profile : Screen("profile")
    object Equipments : Screen("equipments")
}

@Composable
fun NavigationGraph(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    // إنشاء ViewModel واحد مشترك لجميع الشاشات (هذا هو المفتاح)
    val sharedAnomalieViewModel: AnomalieViewModel = viewModel()

    val startDestination = when {
        !isAuthenticated -> Screen.Login.route
        currentUser?.role == "Technicien" -> Screen.TechnicianTasks.route
        currentUser?.role == "Superviseur" -> Screen.Dashboard.route
        currentUser?.role == "Admin" -> Screen.Dashboard.route
        else -> Screen.Login.route
    }

    LaunchedEffect(isAuthenticated, currentUser) {
        if (isAuthenticated) {
            when (currentUser?.role) {
                "Technicien" -> navController.navigate(Screen.TechnicianTasks.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
                "Superviseur", "Admin" -> navController.navigate(Screen.Dashboard.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        } else {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    when (currentUser?.role) {
                        "Technicien" -> navController.navigate(Screen.TechnicianTasks.route)
                        else -> navController.navigate(Screen.Dashboard.route)
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            val dashboardViewModel: DashboardViewModel = viewModel()
            val notificationViewModel: NotificationViewModel = viewModel()

            DashboardScreen(
                dashboardViewModel = dashboardViewModel,
                notificationViewModel = notificationViewModel,
                anomalieViewModel = sharedAnomalieViewModel,  // تمرير نفس الـ ViewModel
                onNavigateToAnomalies = { navController.navigate(Screen.AnomaliesList.route) },
                onNavigateToMap = { navController.navigate(Screen.AnomalyMap.route) },
                onNavigateToTasks = { navController.navigate(Screen.TechnicianTasks.route) },
                onNavigateToEquipments = { navController.navigate(Screen.Equipments.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToAddAnomalie = { navController.navigate(Screen.AddAnomalie.route) }
            )
        }

        composable(Screen.TechnicianTasks.route) {
            TechnicianTasksScreen(
                anomalieViewModel = sharedAnomalieViewModel,
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onAnomalieClick = { anomalieId ->
                    navController.navigate(Screen.AnomalieDetail.createRoute(anomalieId))
                }
            )
        }

        composable(Screen.AnomaliesList.route) {
            AnomaliesListScreen(
                anomalieViewModel = sharedAnomalieViewModel,
                onAnomalieClick = { anomalieId ->
                    navController.navigate(Screen.AnomalieDetail.createRoute(anomalieId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AnomalieDetail.route,
            arguments = listOf(navArgument("anomalieId") { type = NavType.StringType })
        ) { backStackEntry ->
            val anomalieId = backStackEntry.arguments?.getString("anomalieId") ?: ""
            AnomalieDetailScreen(
                anomalieId = anomalieId,
                anomalieViewModel = sharedAnomalieViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AddAnomalie.route) {
            AddAnomalieScreen(
                anomalieViewModel = sharedAnomalieViewModel,
                onAnomalieAdded = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AnomalyMap.route) {
            AnomalyMapScreen(
                anomalieViewModel = sharedAnomalieViewModel,
                onBack = { navController.popBackStack() },
                onAnomalieClick = { anomalieId ->
                    navController.navigate(Screen.AnomalieDetail.createRoute(anomalieId))
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        composable(Screen.Equipments.route) {
            EquipmentsScreen(
                anomalieViewModel = sharedAnomalieViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}