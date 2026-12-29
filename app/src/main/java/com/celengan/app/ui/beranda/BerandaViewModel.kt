package com.celengan.app.ui.beranda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.celengan.app.data.repository.BudgetRepository
import com.celengan.app.data.repository.TransactionRepository
import com.celengan.app.model.BudgetAlertLevel
import com.celengan.app.model.BudgetProgress
import com.celengan.app.model.TransactionItem
import com.celengan.app.model.TransactionType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth

data class BerandaUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val balance: Long = 0L,
    val remainingPercent: Int = 0,
    val budgetAlerts: List<BudgetProgress> = emptyList(),
    val recentTransactions: List<TransactionItem> = emptyList(),
)

class BerandaViewModel(
    transactionRepository: TransactionRepository,
    budgetRepository: BudgetRepository,
) : ViewModel() {

    private val currentMonth = YearMonth.now()

    val uiState: StateFlow<BerandaUiState> = combine(
        transactionRepository.observeByMonth(currentMonth.toString()),
        budgetRepository.observeProgressByMonth(currentMonth.toString()),
    ) { transactions, budgets ->
        val income = transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val expense = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        val balance = income - expense
        val remainingPercent = if (income > 0L) {
            ((balance.coerceAtLeast(0L) * 100L) / income).toInt().coerceIn(0, 100)
        } else {
            0
        }
        val alerts = budgets.filter { it.alertLevel != BudgetAlertLevel.SAFE }

        BerandaUiState(
            currentMonth = currentMonth,
            totalIncome = income,
            totalExpense = expense,
            balance = balance,
            remainingPercent = remainingPercent,
            budgetAlerts = alerts,
            recentTransactions = transactions.take(5),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BerandaUiState(currentMonth = currentMonth),
    )

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val budgetRepository: BudgetRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            BerandaViewModel(transactionRepository, budgetRepository) as T
    }
}
