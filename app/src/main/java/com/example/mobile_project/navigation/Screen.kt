package com.example.mobile_project.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object AdminSetup : Screen("admin_setup")
    object Home : Screen("home")
    object Profile : Screen("profile")
    object UserManagement : Screen("user_management")
    object Notifications : Screen("notifications")
    object CreateReport : Screen("create_report")
    object ReportDetail : Screen("report_detail/{reportId}") {
        fun createRoute(reportId: String) = "report_detail/$reportId"
    }
}
