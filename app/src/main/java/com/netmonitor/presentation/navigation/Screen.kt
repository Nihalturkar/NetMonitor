package com.netmonitor.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    data object Splash : Screen("splash", "Splash")
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object AppUsage : Screen("app_usage", "Apps", Icons.Default.Apps)
    data object Analytics : Screen("analytics", "Analytics", Icons.Default.Analytics)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    data object AppDetail : Screen("app_detail/{packageName}", "App Detail") {
        fun createRoute(packageName: String) = "app_detail/$packageName"
    }

    companion object {
        val bottomNavItems = listOf(Dashboard, AppUsage, Analytics, Settings)
    }
}
