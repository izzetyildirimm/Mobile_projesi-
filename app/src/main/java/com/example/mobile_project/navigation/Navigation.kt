package com.example.mobile_project.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mobile_project.features.auth.presentation.pages.*
import com.example.mobile_project.features.auth.presentation.viewmodel.AuthViewModel
import com.example.mobile_project.features.home.presentation.pages.HomePage
import com.example.mobile_project.features.home.presentation.pages.NotificationsPage
import com.example.mobile_project.features.reports.presentation.pages.CreateReportPage
import com.example.mobile_project.features.reports.presentation.pages.ReportDetailPage

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.authState.collectAsState()

    val startDestination = if (authState.isAuthenticated) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth screens
        composable(Screen.Login.route) {
            LoginPage(
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterPage(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordPage(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminSetup.route) {
            AdminSetupPage(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.AdminSetup.route) { inclusive = true }
                    }
                }
            )
        }

        // Main app screens
        composable(Screen.Home.route) {
            HomePage(
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToUserManagement = { navController.navigate(Screen.UserManagement.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                onNavigateToCreateReport = { navController.navigate(Screen.CreateReport.route) },
                onNavigateToReportDetail = { reportId ->
                    navController.navigate(Screen.ReportDetail.createRoute(reportId))
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfilePage(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.UserManagement.route) {
            AdminManagementPage(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Notifications.route) {
            NotificationsPage(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Report screens
        composable(Screen.CreateReport.route) {
            CreateReportPage(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ReportDetail.route,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId") ?: ""
            ReportDetailPage(
                reportId = reportId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
