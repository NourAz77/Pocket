package com.moneytracker.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

/** Type-safe navigation destinations. */
object Routes {
    @Serializable data object Home
    @Serializable data object History
    @Serializable data object Stats
    @Serializable data object Planning
    @Serializable data object Settings
    @Serializable data object AddTransaction
    @Serializable data class EditTransaction(val transactionId: Long)
}

data class BottomNavItem(val route: Any, val label: String, val icon: ImageVector)

val bottomNavItems = listOf(
    BottomNavItem(Routes.Home, "Home", Icons.Filled.Home),
    BottomNavItem(Routes.History, "History", Icons.Filled.List),
    BottomNavItem(Routes.Stats, "Stats", Icons.Filled.BarChart),
    BottomNavItem(Routes.Planning, "Planning", Icons.Filled.Lightbulb),
    BottomNavItem(Routes.Settings, "Settings", Icons.Filled.Settings),
)
