package com.celengan.app.ui.transaksi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.celengan.app.data.repository.CategoryRepository
import com.celengan.app.data.repository.TransactionRepository
import com.celengan.app.model.Category
import com.celengan.app.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class AddEditTransactionUiState(
    val isEditing: Boolean = false,
    val type: TransactionType = TransactionType.EXPENSE,
    val amountInput: String = "",
    val selectedCategoryId: String? = null,
    val availableCategories: List<Category> = emptyList(),
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val errorMessage: String? = null,
    val isLoading: Boolean = true,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
)

class AddEditTransactionViewModel(
    private val transactionId: String?,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private var allCategories: List<Category> = emptyList()
    private var editingOriginalCategoryId: String? = null

    private val _uiState = MutableStateFlow(
        AddEditTransactionUiState(isEditing = transactionId != null),
    )
    val uiState: StateFlow<AddEditTransactionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            if (transactionId != null) {
                val existing = transactionRepository.getById(transactionId)
                if (existing != null) {
                    editingOriginalCategoryId = existing.categoryId
                    _uiState.update {
                        it.copy(
                            isEditing = true,
                            type = TransactionType.fromName(existing.type),
                            amountInput = existing.amount.toString(),
                            selectedCategoryId = existing.categoryId,
                            date = LocalDate.ofEpochDay(existing.dateEpochDay),
                            note = existing.note,
                        )
                    }
                }
            }
            categoryRepository.observeAll().collect { categories ->
                allCategories = categories
                refreshVisibleCategories()
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun refreshVisibleCategories() {
        _uiState.update { state ->
            val filtered = allCategories.filter { category ->
                category.type == state.type &&
                    (!category.isArchived || category.id == editingOriginalCategoryId)
            }
            val validSelected = state.selectedCategoryId?.takeIf { id ->
                filtered.any { it.id == id }
            } ?: filtered.firstOrNull()?.id
            state.copy(
                availableCategories = filtered,
                selectedCategoryId = validSelected,
            )
        }
    }

    fun selectType(type: TransactionType) {
        if (_uiState.value.type == type) return
        _uiState.update {
            it.copy(type = type, selectedCategoryId = null, errorMessage = null)
        }
        refreshVisibleCategories()
    }

    fun onAmountChange(raw: String) {
        val digitsOnly = raw.filter(Char::isDigit).take(13)
        _uiState.update { it.copy(amountInput = digitsOnly, errorMessage = null) }
    }

    fun setQuickAmount(amount: Long) {
        _uiState.update { it.copy(amountInput = amount.toString(), errorMessage = null) }
    }

    fun selectCategory(categoryId: String) {
        _uiState.update { it.copy(selectedCategoryId = categoryId, errorMessage = null) }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun save() {
        val state = _uiState.value
        val amount = state.amountInput.toLongOrNull() ?: 0L
        if (amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Masukkan nominal lebih dari Rp0.") }
            return
        }
        val categoryId = state.selectedCategoryId
        if (categoryId == null) {
            _uiState.update { it.copy(errorMessage = "Pilih kategori terlebih dahulu.") }
            return
        }
        viewModelScope.launch {
            transactionRepository.saveTransaction(
                existingId = transactionId,
                type = state.type,
                amount = amount,
                categoryId = categoryId,
                date = state.date,
                note = state.note,
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    fun delete() {
        val id = transactionId ?: return
        viewModelScope.launch {
            transactionRepository.deleteTransaction(id)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    class Factory(
        private val transactionId: String?,
        private val transactionRepository: TransactionRepository,
        private val categoryRepository: CategoryRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AddEditTransactionViewModel(
                transactionId = transactionId,
                transactionRepository = transactionRepository,
                categoryRepository = categoryRepository,
            ) as T
    }
}
