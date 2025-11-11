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
import com.kharcha.app.ui.screens.*
import com.kharcha.app.viewmodel.SettingsViewModel
@Composable
fun NavGraph() {
val navController = rememberNavController()
val settingsViewModel: SettingsViewModel = hiltViewModel()
val isPinSet by settingsViewModel.isPinSet.collectAsState(initial = false)
NavHost(
navController = navController,
startDestination = if (isPinSet) "pin_lock" else "home"
) {
composable("pin_lock") {
PinLockScreen(
onUnlocked = { navController.navigate("home") {
popUpTo("pin_lock") { inclusive = true }
}}
)
}
composable("home") {
HomeScreen(navController = navController)
}
composable("add_transaction") {
AddTransactionScreen(navController = navController)
}
composable(
route = "edit_transaction/{id}",
arguments = listOf(navArgument("id") { type = NavType.LongType })
) { backStackEntry ->
val id = backStackEntry.arguments?.getLong("id") ?: 0L
AddTransactionScreen(navController = navController, transactionId = id)
}
composable("categories") {
CategoriesScreen(navController = navController)
}
composable("reports") {
ReportsScreen(navController = navController)
}
composable("settings") {
SettingsScreen(navController = navController)
}
composable("receipt_scan") {
ReceiptScanScreen(navController = navController)
}
composable("voice_input") {
VoiceInputScreen(navController = navController)
}
}
}
