package com.celengan.app.ui.kategori

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.celengan.app.data.repository.CategoryRepository
import com.celengan.app.model.Category
import com.celengan.app.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KategoriUiState(
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val activeCategories: List<Category> = emptyList(),
    val archivedCategories: List<Category> = emptyList(),
    val errorMessage: String? = null,
)

class KategoriViewModel(
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val selectedType = MutableStateFlow(TransactionType.EXPENSE)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<KategoriUiState> = combine(
        categoryRepository.observeAll(),
        selectedType,
        errorMessage,
    ) { allCategories, type, error ->
        val filtered = allCategories.filter { it.type == type }
        KategoriUiState(
            selectedType = type,
            activeCategories = filtered.filter { !it.isArchived },
            archivedCategories = filtered.filter { it.isArchived },
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KategoriUiState(),
    )

    fun selectType(type: TransactionType) {
        selectedType.value = type
    }

    fun clearError() {
        errorMessage.value = null
    }

    fun saveCategory(
        editingId: String?,
        name: String,
        iconName: String,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            errorMessage.value = "Nama kategori wajib diisi."
            return
        }
        viewModelScope.launch {
            if (editingId == null) {
                categoryRepository.addCategory(
                    name = cleanName,
                    type = selectedType.value,
                    iconName = iconName,
                )
            } else {
                categoryRepository.updateCategory(
                    id = editingId,
                    name = cleanName,
                    iconName = iconName,
                )
            }
        }
    }

    fun archiveCategory(id: String) {
        viewModelScope.launch {
            categoryRepository.setArchived(id, archived = true)
        }
    }

    fun restoreCategory(id: String) {
        viewModelScope.launch {
            categoryRepository.setArchived(id, archived = false)
        }
    }

    class Factory(
        private val categoryRepository: CategoryRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            KategoriViewModel(categoryRepository) as T
    }
}
