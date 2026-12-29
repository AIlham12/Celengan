package com.celengan.app.ui.riwayat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.celengan.app.R
import com.celengan.app.core.designsystem.CelenganColors
import com.celengan.app.core.designsystem.CelenganRadius
import com.celengan.app.core.designsystem.CelenganSpacing
import com.celengan.app.core.designsystem.components.CelenganCircleIconButton
import com.celengan.app.core.designsystem.components.CelenganEmptyStateCard
import com.celengan.app.core.designsystem.components.MonthSelectorRow
import com.celengan.app.core.designsystem.resolveCategoryIcon
import com.celengan.app.core.designsystem.tabularNums
import com.celengan.app.core.format.formatCompactRupiah
import com.celengan.app.core.format.formatHeaderDate
import com.celengan.app.core.format.formatRelativeDate
import com.celengan.app.core.format.formatRupiah
import com.celengan.app.model.TransactionItem
import com.celengan.app.model.TransactionType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private val WeekdayLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

@Composable
fun RiwayatScreen(
    viewModel: RiwayatViewModel,
    onEditTransaction: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<TransactionItem?>(null) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    val selectedCategoryLabel = uiState.categories
        .firstOrNull { it.id == uiState.selectedCategoryId }
        ?.name ?: "Semua kategori"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = CelenganSpacing.PageMargin,
            end = CelenganSpacing.PageMargin,
            top = CelenganSpacing.Xl,
            bottom = 104.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Lg),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Xs)) {
                    Text(
                        text = "Catatan keuangan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Riwayat",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                CelenganCircleIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.nav_pengaturan),
                    onClick = onOpenSettings,
                )
            }
        }

        // Month selector (< Desember 2026 >)
        item {
            MonthSelectorRow(
                month = uiState.selectedMonth,
                onPrevious = viewModel::previousMonth,
                onNext = viewModel::nextMonth,
            )
        }

        // Segmented toggle: Kalender | Daftar
        item {
            RiwayatModeToggle(
                selected = uiState.viewMode,
                onSelect = viewModel::setViewMode,
            )
        }

        if (uiState.viewMode == RiwayatViewMode.CALENDAR) {
            item {
                CalendarCard(
                    month = uiState.selectedMonth,
                    dailyTotals = uiState.dailyTotals,
                    selectedDate = uiState.selectedPopupDate,
                    onDayClick = viewModel::openDayPopup,
                )
            }
        } else {
            // Mode Daftar (cari, filter kategori/jenis, grup tanggal)
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("Cari catatan atau kategori...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                        )
                    },
                    trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hapus pencarian",
                                )
                            }
                        }
                    } else {
                        null
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(CelenganRadius.Input),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        FilterChip(
                            selected = uiState.selectedCategoryId != null,
                            onClick = { showCategoryMenu = true },
                            label = { Text(selectedCategoryLabel) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                        DropdownMenu(
                            expanded = showCategoryMenu,
                            onDismissRequest = { showCategoryMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Semua kategori") },
                                onClick = {
                                    viewModel.selectCategory(null)
                                    showCategoryMenu = false
                                },
                            )
                            uiState.categories.forEach { category ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (category.isArchived) "${category.name} (arsip)"
                                            else category.name,
                                        )
                                    },
                                    onClick = {
                                        viewModel.selectCategory(category.id)
                                        showCategoryMenu = false
                                    },
                                )
                            }
                        }
                    }

                    FilterChip(
                        selected = uiState.selectedType == TransactionType.EXPENSE,
                        onClick = { viewModel.selectType(TransactionType.EXPENSE) },
                        label = { Text("Pengeluaran") },
                        shape = CircleShape,
                    )
                    FilterChip(
                        selected = uiState.selectedType == TransactionType.INCOME,
                        onClick = { viewModel.selectType(TransactionType.INCOME) },
                        label = { Text("Pemasukan") },
                        shape = CircleShape,
                    )
                }
            }

            if (uiState.groups.isEmpty()) {
                item {
                    CelenganEmptyStateCard(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        title = "Tidak ada transaksi",
                        description = if (uiState.searchQuery.isNotBlank() ||
                            uiState.selectedCategoryId != null ||
                            uiState.selectedType != null
                        ) {
                            "Coba ubah kata kunci pencarian atau filter."
                        } else {
                            "Belum ada transaksi yang tercatat di bulan ini."
                        },
                    )
                }
            } else {
                items(uiState.groups, key = { it.epochDay }) { group ->
                    val semantic = CelenganColors.semantic
                    val netColor = when {
                        group.netAmount > 0L -> semantic.income
                        group.netAmount < 0L -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = formatRelativeDate(group.epochDay),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = formatRupiah(group.netAmount, showSign = true),
                                style = MaterialTheme.typography.labelMedium.tabularNums(),
                                color = netColor,
                            )
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(CelenganRadius.Card),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 2.dp,
                        ) {
                            Column {
                                group.items.forEachIndexed { index, tx ->
                                    RiwayatRow(
                                        item = tx,
                                        useErrorForExpense = false,
                                        onClick = { onEditTransaction(tx.id) },
                                        onDelete = { deleteTarget = tx },
                                    )
                                    if (index < group.items.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = CelenganSpacing.Lg),
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Popup Detail Harian (dari Stitch "Riwayat — Popup Detail Harian")
    uiState.popupDetail?.let { detail ->
        DailyDetailDialog(
            state = detail,
            onDismiss = viewModel::closeDayPopup,
            onPreviousDay = { viewModel.stepPopupDay(-1) },
            onNextDay = { viewModel.stepPopupDay(1) },
            onEditTransaction = { txId ->
                viewModel.closeDayPopup()
                onEditTransaction(txId)
            },
            onDeleteTransaction = { tx -> deleteTarget = tx },
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus transaksi?") },
            text = {
                Text(
                    "Transaksi \"${target.note.ifBlank { target.categoryName }}\" sebesar ${formatRupiah(target.amount)} akan dihapus.",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTransaction(target.id)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun RiwayatModeToggle(
    selected: RiwayatViewMode,
    onSelect: (RiwayatViewMode) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CelenganSpacing.Xs),
            horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Xs),
        ) {
            RiwayatViewMode.entries.forEach { mode ->
                val isSelected = selected == mode
                Surface(
                    onClick = { onSelect(mode) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarCard(
    month: YearMonth,
    dailyTotals: Map<Long, DailyTotals>,
    selectedDate: LocalDate?,
    onDayClick: (LocalDate) -> Unit,
) {
    val today = remember { LocalDate.now() }
    val weeks = remember(month) { buildCalendarWeeks(month) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CelenganRadius.Card),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = CelenganSpacing.Sm, vertical = CelenganSpacing.Lg),
            verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm),
        ) {
            // Weekday header (Sen - Min)
            Row(modifier = Modifier.fillMaxWidth()) {
                WeekdayLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Calendar rows
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    week.forEach { date ->
                        val isCurrentMonth = YearMonth.from(date) == month
                        val isToday = date == today
                        val isSelected = date == selectedDate
                        val totals = if (isCurrentMonth) dailyTotals[date.toEpochDay()] else null

                        CalendarDayCell(
                            dayNumber = date.dayOfMonth,
                            isCurrentMonth = isCurrentMonth,
                            isHighlighted = isToday || isSelected,
                            income = totals?.income ?: 0L,
                            expense = totals?.expense ?: 0L,
                            onClick = { onDayClick(date) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    isCurrentMonth: Boolean,
    isHighlighted: Boolean,
    income: Long,
    expense: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = CelenganColors.semantic
    val shape = RoundedCornerShape(10.dp)
    val highlighted = isHighlighted && isCurrentMonth
    val bgColor = if (highlighted) MaterialTheme.colorScheme.primaryContainer else Color.Transparent

    Column(
        modifier = modifier
            .heightIn(min = 60.dp)
            .alpha(if (isCurrentMonth) 1f else 0.35f)
            .clip(shape)
            .background(bgColor)
            .then(
                if (highlighted) {
                    Modifier.border(1.dp, MaterialTheme.colorScheme.primary, shape)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (highlighted) MaterialTheme.colorScheme.primary else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.labelSmall.tabularNums(),
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
                color = if (highlighted) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }

        if (income > 0L) {
            Text(
                text = formatCompactRupiah(income),
                style = MaterialTheme.typography.labelSmall.tabularNums().copy(
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                ),
                color = semantic.income,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (expense > 0L) {
            Text(
                text = formatCompactRupiah(expense),
                style = MaterialTheme.typography.labelSmall.tabularNums().copy(
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                ),
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DailyDetailDialog(
    state: DailyPopupState,
    onDismiss: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onEditTransaction: (String) -> Unit,
    onDeleteTransaction: (TransactionItem) -> Unit,
) {
    val semantic = CelenganColors.semantic
    val netColor = when {
        state.net > 0L -> semantic.income
        state.net < 0L -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CelenganSpacing.PageMargin),
            shape = RoundedCornerShape(CelenganRadius.Card),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(CelenganSpacing.Xl),
                verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Lg),
            ) {
                // Top Row: label + close X
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Detail harian",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup detail harian",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Plain < Tanggal > stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onPreviousDay) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Hari sebelumnya",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = state.date.formatHeaderDate(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onNextDay) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Hari berikutnya",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // Summary Strip (Masuk | Keluar | Selisih)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(CelenganRadius.Input),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(CelenganSpacing.Md),
                        horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Xs),
                    ) {
                        SummaryColumn(
                            label = "Masuk",
                            value = formatRupiah(state.totalIncome, showSign = state.totalIncome > 0L),
                            valueColor = semantic.income,
                            modifier = Modifier.weight(1f),
                        )
                        SummaryColumn(
                            label = "Keluar",
                            value = formatRupiah(-state.totalExpense),
                            valueColor = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f),
                        )
                        SummaryColumn(
                            label = "Selisih",
                            value = formatRupiah(state.net, showSign = true),
                            valueColor = netColor,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Scrollable transaction list
                if (state.items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = CelenganSpacing.Xl),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "Tidak ada transaksi pada tanggal ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        state.items.forEachIndexed { index, tx ->
                            RiwayatRow(
                                item = tx,
                                useErrorForExpense = true,
                                horizontalStartPadding = 0.dp,
                                onClick = { onEditTransaction(tx.id) },
                                onDelete = { onDeleteTransaction(tx) },
                            )
                            if (index < state.items.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }

                // Bottom Tutup button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = "Tutup",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.tabularNums(),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RiwayatRow(
    item: TransactionItem,
    useErrorForExpense: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    horizontalStartPadding: androidx.compose.ui.unit.Dp = CelenganSpacing.Lg,
) {
    val semantic = CelenganColors.semantic
    val isIncome = item.type == TransactionType.INCOME
    val chipBg = if (isIncome) semantic.incomeContainer else MaterialTheme.colorScheme.primaryContainer
    val chipFg = if (isIncome) semantic.onIncomeContainer else MaterialTheme.colorScheme.onPrimaryContainer
    val amountColor = when {
        isIncome -> semantic.income
        useErrorForExpense -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    val title = item.note.ifBlank { item.categoryName }
    val subtitle = if (item.categoryArchived) "${item.categoryName} (arsip)" else item.categoryName

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(
                start = horizontalStartPadding,
                end = CelenganSpacing.Xs,
                top = 8.dp,
                bottom = 8.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Md),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(chipBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = resolveCategoryIcon(item.categoryIconName),
                contentDescription = null,
                tint = chipFg,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = formatRupiah(
                amount = if (isIncome) item.amount else -item.amount,
                showSign = isIncome,
            ),
            style = MaterialTheme.typography.titleSmall.tabularNums(),
            color = amountColor,
        )
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Hapus $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** Menghasilkan daftar minggu (Senin–Minggu) untuk bulan tertentu. */
private fun buildCalendarWeeks(month: YearMonth): List<List<LocalDate>> {
    val firstDayOfMonth = month.atDay(1)
    val lastDayOfMonth = month.atEndOfMonth()
    val startOffset = firstDayOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value
    val gridStart = firstDayOfMonth.minusDays(startOffset.toLong())
    val endOffset = DayOfWeek.SUNDAY.value - lastDayOfMonth.dayOfWeek.value
    val gridEnd = lastDayOfMonth.plusDays(endOffset.toLong())

    val days = mutableListOf<LocalDate>()
    var current = gridStart
    while (!current.isAfter(gridEnd)) {
        days.add(current)
        current = current.plusDays(1)
    }
    return days.chunked(7)
}
