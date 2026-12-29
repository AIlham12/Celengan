package com.celengan.app.ui.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.celengan.app.data.repository.CategoryRepository
import com.celengan.app.data.repository.TransactionRepository
import com.celengan.app.model.Category
import com.celengan.app.model.TransactionItem
import com.celengan.app.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class RiwayatViewMode(val label: String) {
    CALENDAR("Kalender"),
    LIST("Daftar"),
}

data class DailyTotals(
    val income: Long = 0L,
    val expense: Long = 0L,
) {
    val net: Long get() = income - expense
}

data class DailyPopupState(
    val date: LocalDate,
    val totalIncome: Long,
    val totalExpense: Long,
    val items: List<TransactionItem>,
) {
    val net: Long get() = totalIncome - totalExpense
}

data class TransactionDateGroup(
    val epochDay: Long,
    val netAmount: Long,
    val items: List<TransactionItem>,
)

data class RiwayatUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val viewMode: RiwayatViewMode = RiwayatViewMode.CALENDAR,
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val selectedType: TransactionType? = null,
    val categories: List<Category> = emptyList(),
    val groups: List<TransactionDateGroup> = emptyList(),
    val dailyTotals: Map<Long, DailyTotals> = emptyMap(),
    val selectedPopupDate: LocalDate? = null,
    val popupDetail: DailyPopupState? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class RiwayatViewModel(
    private val transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val viewMode = MutableStateFlow(RiwayatViewMode.CALENDAR)
    private val selectedPopupDate = MutableStateFlow<LocalDate?>(null)
    private val searchQuery = MutableStateFlow("")
    private val selectedCategoryId = MutableStateFlow<String?>(null)
    private val selectedType = MutableStateFlow<TransactionType?>(null)

    private val monthTransactions = selectedMonth.flatMapLatest { month ->
        transactionRepository.observeByMonth(month.toString())
    }

    private val listFilters = combine(
        searchQuery,
        selectedCategoryId,
        selectedType,
    ) { q, cat, type -> Triple(q, cat, type) }

    private val modeState = combine(
        viewMode,
        selectedPopupDate,
    ) { mode, popupDate -> mode to popupDate }

    val uiState: StateFlow<RiwayatUiState> = combine(
        selectedMonth,
        monthTransactions,
        categoryRepository.observeAll(),
        listFilters,
        modeState,
    ) { month, transactions, categories, filters, modeAndPopup ->
        val (query, categoryId, typeFilter) = filters
        val (currentMode, popupDate) = modeAndPopup
        val trimmedQuery = query.trim().lowercase()

        // Total harian (tanpa filter pencarian) untuk tampilan Kalender & Popup Detail
        val dailyTotals = transactions
            .groupBy { it.dateEpochDay }
            .mapValues { (_, items) ->
                DailyTotals(
                    income = items.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                    expense = items.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
                )
            }

        val popupDetail = popupDate?.let { date ->
            val dayItems = transactions.filter { it.dateEpochDay == date.toEpochDay() }
            val totals = dailyTotals[date.toEpochDay()] ?: DailyTotals()
            DailyPopupState(
                date = date,
                totalIncome = totals.income,
                totalExpense = totals.expense,
                items = dayItems,
            )
        }

        // Data terfilter untuk mode Daftar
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
            viewMode = currentMode,
            searchQuery = query,
            selectedCategoryId = categoryId,
            selectedType = typeFilter,
            categories = categories,
            groups = groups,
            dailyTotals = dailyTotals,
            selectedPopupDate = popupDate,
            popupDetail = popupDetail,
        )
    }.flowOn(Dispatchers.Default)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RiwayatUiState(),
    )

    fun setViewMode(mode: RiwayatViewMode) {
        viewMode.value = mode
    }

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun openDayPopup(date: LocalDate) {
        val targetMonth = YearMonth.from(date)
        if (targetMonth != selectedMonth.value) {
            selectedMonth.value = targetMonth
        }
        selectedPopupDate.value = date
    }

    fun closeDayPopup() {
        selectedPopupDate.value = null
    }

    fun stepPopupDay(deltaDays: Long) {
        val current = selectedPopupDate.value ?: return
        openDayPopup(current.plusDays(deltaDays))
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
