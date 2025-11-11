package com.kharcha.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kharcha.app.ui.auth.AuthScreen
import com.kharcha.app.ui.home.HomeScreen
import com.kharcha.app.ui.settings.SettingsScreen
import com.kharcha.app.ui.transaction.AddTransactionScreen
import com.kharcha.app.viewmodel.SettingsViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val biometricEnabled by settingsViewModel.biometricEnabled.collectAsState(initial = false)

    NavHost(
        navController = navController,
        startDestination = if (biometricEnabled) "auth" else "home"
    ) {
        composable("auth") {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate("home") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(navController = navController)
        }

        composable("add_transaction") {
            AddTransactionScreen(
                navController = navController,
                transactionId = null
            )
        }

        composable(
            route = "edit_transaction/{transactionId}",
            arguments = listOf(navArgument("transactionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getLong("transactionId")
            AddTransactionScreen(
                navController = navController,
                transactionId = transactionId
            )
        }

        composable("settings") {
            SettingsScreen(navController = navController)
        }
    }
}
