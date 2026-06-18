package com.example.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.viewmodel.GrievanceViewModel

@Composable
fun GrievanceApp(
    viewModel: GrievanceViewModel = viewModel()
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        // LOGIN ROUTE
        composable(
            route = "login",
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { role ->
                    if (role == "Officer") {
                        navController.navigate("officer_dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        navController.navigate("citizen_dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        // REGISTER ROUTE
        composable(
            route = "register",
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.navigate("citizen_dashboard") {
                        popUpTo("register") { inclusive = true }
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // CITIZEN DASHBOARD ROUTE
        composable(
            route = "citizen_dashboard",
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            CitizenDashboardScreen(
                viewModel = viewModel,
                onNavigateToSubmit = {
                    navController.navigate("submit_complaint")
                },
                onNavigateToDetail = { id ->
                    navController.navigate("complaint_detail/$id")
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("citizen_dashboard") { inclusive = true }
                    }
                }
            )
        }

        // SUBMIT NEW COMPLAINT ROUTE
        composable(
            route = "submit_complaint",
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            SubmitComplaintScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSubmitSuccess = {
                    navController.popBackStack()
                }
            )
        }

        // COMPLAINT DETAILS ROUTE
        composable(
            route = "complaint_detail/{complaintId}",
            arguments = listOf(
                navArgument("complaintId") { type = NavType.IntType }
            ),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) { backStackEntry ->
            val complaintId = backStackEntry.arguments?.getInt("complaintId") ?: 0
            ComplaintDetailScreen(
                complaintId = complaintId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // OFFICER DASHBOARD ROUTE
        composable(
            route = "officer_dashboard",
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            OfficerDashboardScreen(
                viewModel = viewModel,
                onNavigateToDetail = { id ->
                    navController.navigate("complaint_detail/$id")
                },
                onNavigateToAnalytics = {
                    navController.navigate("analytics")
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("officer_dashboard") { inclusive = true }
                    }
                }
            )
        }

        // ANALYTICS & REPORTS ROUTE
        composable(
            route = "analytics",
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            AnalyticsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
