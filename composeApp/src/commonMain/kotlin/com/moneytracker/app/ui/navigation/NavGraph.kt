package com.moneytracker.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.moneytracker.app.ui.addtransaction.AddTransactionScreen
import com.moneytracker.app.ui.history.HistoryScreen
import com.moneytracker.app.ui.home.HomeScreen
import com.moneytracker.app.ui.planning.PlanningScreen
import com.moneytracker.app.ui.settings.SettingsScreen
import com.moneytracker.app.ui.stats.StatsScreen

private val fabRoutes = listOf(Routes.Home::class, Routes.History::class)

@Composable
fun MoneyTrackerAppScaffold() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showFab = currentDestination?.hierarchy?.any { destination -> fabRoutes.any { destination.hasRoute(it) } } == true

    Scaffold(
        bottomBar = { MoneyTrackerBottomNavBar(navController) },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(onClick = { navController.navigate(Routes.AddTransaction) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add transaction")
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Home,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<Routes.Home> {
                HomeScreen(onEditTransaction = { id -> navController.navigate(Routes.EditTransaction(id)) })
            }
            composable<Routes.History> {
                HistoryScreen(onEditTransaction = { id -> navController.navigate(Routes.EditTransaction(id)) })
            }
            composable<Routes.Stats> { StatsScreen() }
            composable<Routes.Planning> { PlanningScreen() }
            composable<Routes.Settings> { SettingsScreen() }
            composable<Routes.AddTransaction> {
                AddTransactionScreen(onDone = { navController.popBackStack() })
            }
            composable<Routes.EditTransaction> { backStackEntry ->
                val route = backStackEntry.toRoute<Routes.EditTransaction>()
                AddTransactionScreen(transactionId = route.transactionId, onDone = { navController.popBackStack() })
            }
        }
    }
}
