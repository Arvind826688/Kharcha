package com.example.kharcha.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kharcha.ui.add.AddExpenseScreen
import com.example.kharcha.ui.category.CategoryScreen
import com.example.kharcha.ui.home.HomeScreen
import com.example.kharcha.ui.pin.PinLockScreen
import com.example.kharcha.ui.reports.ReportsScreen
import com.example.kharcha.ui.settings.SettingsScreen
import com.example.kharcha.ui.PredictionScreen

/**
 * Main navigation graph for the app.
 */
@Composable
fun NavGraph(
    pinEnabled: Boolean
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = if (pinEnabled) "pin_lock" else "home",
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars)
    ) {
        composable("home") {
            HomeScreen(navController = navController)
        }

        composable("add_expense") {
            AddExpenseScreen(
                navController = navController,
                expenseId = null
            )
        }

        composable(
            route = "edit_expense/{expenseId}",
            arguments = listOf(navArgument("expenseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getLong("expenseId")
            AddExpenseScreen(
                navController = navController,
                expenseId = expenseId
            )
        }

        composable("reports") {
            ReportsScreen(navController = navController)
        }

        composable("predictions") {
            PredictionScreen()
        }

        composable("categories") {
            CategoryScreen(navController = navController)
        }

        composable("settings") {
            SettingsScreen(navController = navController)
        }

        composable("pin_lock") {
            PinLockScreen(navController = navController)
        }
    }
}
