package com.example.kharcha.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.kharcha.viewmodel.PredictionUiState
import com.example.kharcha.viewmodel.PredictionViewModel

@Composable
fun PredictionScreen(viewModel: PredictionViewModel = hiltViewModel()) {
    val uiState by viewModel.predictionUiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (val state = uiState) {
            is PredictionUiState.Loading -> {
                CircularProgressIndicator()
            }
            is PredictionUiState.Success -> {
                Text(text = "Predicted expense for next month:")
                Text(text = "₹${String.format("%.2f", state.predictedExpense)}")
            }
        }
    }
}
