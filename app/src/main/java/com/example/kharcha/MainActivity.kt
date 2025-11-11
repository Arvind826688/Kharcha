package com.example.kharcha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.kharcha.navigation.NavGraph
import com.example.kharcha.theme.KharchaTheme
import com.example.kharcha.utils.RecurringExpenseHelper
import com.example.kharcha.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main entry point of the Kharcha app.
 * Handles navigation and processes recurring expenses on startup.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var recurringExpenseHelper: RecurringExpenseHelper

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Process recurring expenses on app startup
        CoroutineScope(Dispatchers.IO).launch {
            recurringExpenseHelper.processRecurringExpenses()
        }

        setContent {
            val pinEnabled by viewModel.pinEnabled.collectAsState(initial = false)
            KharchaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph(pinEnabled = pinEnabled)
                }
            }
        }
    }
}
