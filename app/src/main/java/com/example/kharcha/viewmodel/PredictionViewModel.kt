package com.example.kharcha.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.ml.ExpensePredictor
import com.example.kharcha.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PredictionViewModel @Inject constructor(
    expenseRepository: ExpenseRepository,
    private val expensePredictor: ExpensePredictor
) : ViewModel() {

    val predictionUiState: StateFlow<PredictionUiState> = expenseRepository.getAllExpenses()
        .map { expenses ->
            val prediction = expensePredictor.predictNextMonthExpense(expenses)
            PredictionUiState.Success(prediction)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PredictionUiState.Loading
        )
}

sealed interface PredictionUiState {
    object Loading : PredictionUiState
    data class Success(val predictedExpense: Double) : PredictionUiState
}
