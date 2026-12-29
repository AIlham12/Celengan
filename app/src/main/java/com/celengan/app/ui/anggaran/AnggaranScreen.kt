package com.celengan.app.ui.anggaran

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.celengan.app.R
import com.celengan.app.core.designsystem.CelenganColors
import com.celengan.app.core.designsystem.CelenganRadius
import com.celengan.app.core.designsystem.CelenganSpacing
import com.celengan.app.core.designsystem.components.CelenganCard
import com.celengan.app.core.designsystem.components.CelenganCircleIconButton
import com.celengan.app.core.designsystem.components.CelenganEmptyStateCard
import com.celengan.app.core.designsystem.components.MonthSelectorRow
import com.celengan.app.core.designsystem.resolveCategoryIcon
import com.celengan.app.core.designsystem.tabularNums
import com.celengan.app.core.format.formatMonthName
import com.celengan.app.core.format.formatRupiah
import com.celengan.app.model.BudgetAlertLevel
import com.celengan.app.model.BudgetProgress
import com.celengan.app.model.Category

@Composable
fun AnggaranScreen(
    viewModel: AnggaranViewModel,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val semantic = CelenganColors.semantic
    var showDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetProgress?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = CelenganSpacing.PageMargin,
            end = CelenganSpacing.PageMargin,
            top = CelenganSpacing.Xl,
            bottom = 104.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Xl),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Xs)) {
                    Text(
                        text = uiState.selectedMonth.formatMonthName(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Anggaran",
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

        item {
            MonthSelectorRow(
                month = uiState.selectedMonth,
                onPrevious = viewModel::previousMonth,
                onNext = viewModel::nextMonth,
            )
        }

        // Hero Card Maroon Total Anggaran
        item {
            CelenganCard(containerColor = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Total batas anggaran",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    )
                    Surface(
                        shape = CircleShape,
                        color = semantic.accent,
                        contentColor = semantic.onAccent,
                    ) {
                        Text(
                            text = "${uiState.totalUsagePercent}% terpakai",
                            style = MaterialTheme.typography.labelSmall.tabularNums(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(CelenganSpacing.Md))
                Text(
                    text = formatRupiah(uiState.totalLimit),
                    style = MaterialTheme.typography.displayMedium.tabularNums(),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.height(CelenganSpacing.Xs))
                Text(
                    text = "Terpakai ${formatRupiah(uiState.totalSpent)} • Sisa ${formatRupiah(uiState.totalRemaining)}",
                    style = MaterialTheme.typography.bodySmall.tabularNums(),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                )
                if (uiState.totalLimit > 0L) {
                    Spacer(modifier = Modifier.height(CelenganSpacing.Md))
                    val barFraction = (uiState.totalUsagePercent / 100f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(barFraction)
                                .clip(CircleShape)
                                .background(semantic.accent),
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Batas per kategori",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    onClick = {
                        editingBudget = null
                        showDialog = true
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Atur batas",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }

        if (uiState.items.isEmpty()) {
            item {
                CelenganEmptyStateCard(
                    icon = Icons.Rounded.PieChart,
                    title = "Belum ada anggaran",
                    description = "Ketuk Atur batas untuk menetapkan batas pengeluaran bulanan per kategori.",
                )
            }
        } else {
            items(uiState.items, key = { it.budgetId }) { budget ->
                BudgetProgressCard(
                    item = budget,
                    onClick = {
                        editingBudget = budget
                        showDialog = true
                    },
                )
            }
        }
    }

    if (showDialog) {
        BudgetFormDialog(
            expenseCategories = uiState.expenseCategories,
            editingBudget = editingBudget,
            onDismiss = { showDialog = false },
            onSave = { categoryId, limit ->
                viewModel.saveBudget(categoryId, limit)
                showDialog = false
            },
            onDelete = editingBudget?.let { target ->
                {
                    viewModel.deleteBudget(target.budgetId)
                    showDialog = false
                }
            },
        )
    }
}

@Composable
private fun BudgetProgressCard(
    item: BudgetProgress,
    onClick: () -> Unit,
) {
    val semantic = CelenganColors.semantic
    val (badgeBg, badgeFg, barColor) = when (item.alertLevel) {
        BudgetAlertLevel.EXCEEDED -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            MaterialTheme.colorScheme.error,
        )
        BudgetAlertLevel.WARNING -> Triple(
            semantic.warningContainer,
            semantic.onWarningContainer,
            semantic.warning,
        )
        BudgetAlertLevel.SAFE -> Triple(
            semantic.incomeContainer,
            semantic.onIncomeContainer,
            semantic.income,
        )
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CelenganRadius.Card),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(CelenganSpacing.Lg),
            verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Md),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = resolveCategoryIcon(item.categoryIconName),
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = item.categoryName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${formatRupiah(item.spentAmount)} / ${formatRupiah(item.limitAmount)}",
                            style = MaterialTheme.typography.bodySmall.tabularNums(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = badgeBg,
                    contentColor = badgeFg,
                ) {
                    Text(
                        text = "${item.usagePercent}%",
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth((item.usagePercent / 100f).coerceIn(0f, 1f))
                        .clip(CircleShape)
                        .background(barColor),
                )
            }
        }
    }
}

@Composable
private fun BudgetFormDialog(
    expenseCategories: List<Category>,
    editingBudget: BudgetProgress?,
    onDismiss: () -> Unit,
    onSave: (categoryId: String, limitAmount: Long) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var selectedCategoryId by remember {
        mutableStateOf(editingBudget?.categoryId ?: expenseCategories.firstOrNull()?.id)
    }
    var amountInput by remember {
        mutableStateOf(editingBudget?.limitAmount?.toString() ?: "")
    }
    var categoryExpanded by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val selectedCategoryName = editingBudget?.categoryName
        ?: expenseCategories.firstOrNull { it.id == selectedCategoryId }?.name
        ?: "Pilih kategori"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (editingBudget == null) "Atur anggaran kategori" else "Ubah batas anggaran")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Md)) {
                Box {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(CelenganRadius.Input))
                            .clickable(enabled = editingBudget == null) { categoryExpanded = true },
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = CelenganSpacing.Lg),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = selectedCategoryName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (editingBudget == null) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = null,
                                )
                            }
                        }
                    }
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                    ) {
                        expenseCategories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    selectedCategoryId = category.id
                                    categoryExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { raw ->
                        amountInput = raw.filter(Char::isDigit).take(13)
                        errorText = null
                    },
                    label = { Text("Batas bulanan") },
                    prefix = { Text("Rp ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorText != null,
                    supportingText = {
                        val parsed = amountInput.toLongOrNull() ?: 0L
                        when {
                            errorText != null -> Text(errorText!!)
                            parsed > 0L -> Text(formatRupiah(parsed))
                        }
                    },
                    shape = RoundedCornerShape(CelenganRadius.Input),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val catId = selectedCategoryId
                    val amount = amountInput.toLongOrNull() ?: 0L
                    when {
                        catId == null -> errorText = "Pilih kategori terlebih dahulu."
                        amount <= 0L -> errorText = "Masukkan nominal lebih dari Rp0."
                        else -> onSave(catId, amount)
                    }
                },
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                    ) {
                        Text("Hapus")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Batal")
                }
            }
        },
    )
}
