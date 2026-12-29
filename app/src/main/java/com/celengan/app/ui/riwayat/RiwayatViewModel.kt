package com.celengan.app.ui.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.celengan.app.data.repository.CategoryRepository
import com.celengan.app.data.repository.TransactionRepository
import com.celengan.app.model.Category
import com.celengan.app.model.TransactionItem
import com.celengan.app.model.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

data class TransactionDateGroup(
    val epochDay: Long,
    val netAmount: Long,
    val items: List<TransactionItem>,
)

data class RiwayatUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val selectedType: TransactionType? = null,
    val categories: List<Category> = emptyList(),
    val groups: List<TransactionDateGroup> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class RiwayatViewModel(
    private val transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val searchQuery = MutableStateFlow("")
    private val selectedCategoryId = MutableStateFlow<String?>(null)
    private val selectedType = MutableStateFlow<TransactionType?>(null)

    private val monthTransactions = selectedMonth.flatMapLatest { month ->
        transactionRepository.observeByMonth(month.toString())
    }

    val uiState: StateFlow<RiwayatUiState> = combine(
        selectedMonth,
        monthTransactions,
        categoryRepository.observeAll(),
        combine(searchQuery, selectedCategoryId, selectedType) { q, cat, type -> Triple(q, cat, type) },
    ) { month, transactions, categories, filters ->
        val (query, categoryId, typeFilter) = filters
        val trimmedQuery = query.trim().lowercase()

        val filtered = transactions.filter { tx ->
            val matchesQuery = trimmedQuery.isEmpty() ||
                tx.note.lowercase().contains(trimmedQuery) ||
                tx.categoryName.lowercase().contains(trimmedQuery)
            val matchesCategory = categoryId == null || tx.categoryId == categoryId
            val matchesType = typeFilter == null || tx.type == typeFilter
            matchesQuery && matchesCategory && matchesType
        }

        val groups = filtered
            .groupBy { it.dateEpochDay }
            .entries
            .sortedByDescending { it.key }
            .map { (day, items) ->
                val net = items.sumOf { tx ->
                    if (tx.type == TransactionType.INCOME) tx.amount else -tx.amount
                }
                TransactionDateGroup(epochDay = day, netAmount = net, items = items)
            }

        RiwayatUiState(
            selectedMonth = month,
            searchQuery = query,
            selectedCategoryId = categoryId,
            selectedType = typeFilter,
            categories = categories,
            groups = groups,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RiwayatUiState(),
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(categoryId: String?) {
        selectedCategoryId.value = categoryId
    }

    fun selectType(type: TransactionType?) {
        selectedType.value = if (selectedType.value == type) null else type
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(id)
        }
    }

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val categoryRepository: CategoryRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            RiwayatViewModel(transactionRepository, categoryRepository) as T
    }
}
