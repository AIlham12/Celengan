package com.celengan.app.ui.anggaran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.celengan.app.data.repository.BudgetRepository
import com.celengan.app.data.repository.CategoryRepository
import com.celengan.app.model.BudgetProgress
import com.celengan.app.model.Category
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

data class AnggaranUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val items: List<BudgetProgress> = emptyList(),
    val expenseCategories: List<Category> = emptyList(),
    val totalLimit: Long = 0L,
    val totalSpent: Long = 0L,
) {
    val totalRemaining: Long get() = totalLimit - totalSpent
    val totalUsagePercent: Int
        get() = if (totalLimit > 0L) ((totalSpent * 100L) / totalLimit).toInt() else 0
}

@OptIn(ExperimentalCoroutinesApi::class)
class AnggaranViewModel(
    private val budgetRepository: BudgetRepository,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())

    private val monthBudgets = selectedMonth.flatMapLatest { month ->
        budgetRepository.observeProgressByMonth(month.toString())
    }

    val uiState: StateFlow<AnggaranUiState> = combine(
        selectedMonth,
        monthBudgets,
        categoryRepository.observeActiveByType(TransactionType.EXPENSE),
    ) { month, budgets, expenseCategories ->
        AnggaranUiState(
            selectedMonth = month,
            items = budgets,
            expenseCategories = expenseCategories,
            totalLimit = budgets.sumOf { it.limitAmount },
            totalSpent = budgets.sumOf { it.spentAmount },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnggaranUiState(),
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun saveBudget(categoryId: String, limitAmount: Long) {
        if (limitAmount <= 0L) return
        viewModelScope.launch {
            budgetRepository.saveBudget(
                categoryId = categoryId,
                yearMonth = selectedMonth.value.toString(),
                limitAmount = limitAmount,
            )
        }
    }

    fun deleteBudget(budgetId: String) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(budgetId)
        }
    }

    class Factory(
        private val budgetRepository: BudgetRepository,
        private val categoryRepository: CategoryRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AnggaranViewModel(budgetRepository, categoryRepository) as T
    }
}
