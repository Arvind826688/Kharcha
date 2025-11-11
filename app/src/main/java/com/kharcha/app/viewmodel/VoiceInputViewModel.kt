package com.kharcha.app.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kharcha.app.data.model.CategoryEntity
import com.kharcha.app.data.model.TransactionEntity
import com.kharcha.app.data.repository.CategoryRepository
import com.kharcha.app.data.repository.TransactionRepository
import com.kharcha.app.voice.VoiceInputParser
import com.kharcha.app.voice.VoiceTransactionData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class VoiceInputViewModel @Inject constructor(
private val voiceInputParser: VoiceInputParser,
private val transactionRepository: TransactionRepository,
private val categoryRepository: CategoryRepository
) : ViewModel() {
private val _voiceTransactionData = MutableStateFlow<VoiceTransactionData?>(null)
val voiceTransactionData: StateFlow<VoiceTransactionData?> = _voiceTransactionData.as
fun parseVoiceInput(text: String) {
viewModelScope.launch {
val data = voiceInputParser.parseVoiceInput(text)
_voiceTransactionData.value = data
}
}
suspend fun saveTransaction() {
val data = _voiceTransactionData.value ?: return
var category = categoryRepository.findByNameAndType(data.category, data.type)
if (category == null) {
val categoryId = categoryRepository.insert(CategoryEntity(name = data.categor
category = categoryRepository.getById(categoryId)
}
val transaction = TransactionEntity(
type = data.type,
amount = data.amount ?: 0.0,
categoryId = category?.id ?: 1,
note = data.note,
date = data.date
)
transactionRepository.insert(transaction)
}
}
