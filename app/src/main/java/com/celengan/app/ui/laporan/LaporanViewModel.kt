package com.celengan.app.ui.laporan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.celengan.app.data.repository.TransactionRepository
import com.celengan.app.model.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth

data class CategoryBreakdownItem(
    val categoryId: String,
    val categoryName: String,
    val amount: Long,
    val percent: Int,
)

data class LaporanUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val previousMonth: YearMonth = YearMonth.now().minusMonths(1),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val prevIncome: Long = 0L,
    val prevExpense: Long = 0L,
    val expenseBreakdown: List<CategoryBreakdownItem> = emptyList(),
) {
    val netBalance: Long get() = totalIncome - totalExpense
    val expenseDiff: Long get() = totalExpense - prevExpense
    val incomeDiff: Long get() = totalIncome - prevIncome
}

@OptIn(ExperimentalCoroutinesApi::class)
class LaporanViewModel(
    private val transactionRepository: TransactionRepository,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<LaporanUiState> = selectedMonth.flatMapLatest { month ->
        val prevMonth = month.minusMonths(1)
        combine(
            transactionRepository.observeByMonth(month.toString()),
            transactionRepository.observeByMonth(prevMonth.toString()),
        ) { currentTxs, prevTxs ->
            val currentIncome = currentTxs
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            val currentExpenses = currentTxs.filter { it.type == TransactionType.EXPENSE }
            val currentExpenseTotal = currentExpenses.sumOf { it.amount }

            val prevIncome = prevTxs
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            val prevExpense = prevTxs
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }

            val breakdown = currentExpenses
                .groupBy { it.categoryId }
                .map { (catId, items) ->
                    val sum = items.sumOf { it.amount }
                    val name = items.first().categoryName
                    val pct = if (currentExpenseTotal > 0L) {
                        ((sum * 100L) / currentExpenseTotal).toInt()
                    } else {
                        0
                    }
                    CategoryBreakdownItem(
                        categoryId = catId,
                        categoryName = name,
                        amount = sum,
                        percent = pct,
                    )
                }
                .sortedByDescending { it.amount }

            LaporanUiState(
                selectedMonth = month,
                previousMonth = prevMonth,
                totalIncome = currentIncome,
                totalExpense = currentExpenseTotal,
                prevIncome = prevIncome,
                prevExpense = prevExpense,
                expenseBreakdown = breakdown,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LaporanUiState(),
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    class Factory(
        private val transactionRepository: TransactionRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LaporanViewModel(transactionRepository) as T
    }
}
