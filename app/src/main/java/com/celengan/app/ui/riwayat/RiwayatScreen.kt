package com.celengan.app.ui.riwayat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ArrowDropDown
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.celengan.app.core.format.formatRelativeDate
import com.celengan.app.core.format.formatRupiah
import com.celengan.app.model.TransactionItem
import com.celengan.app.model.TransactionType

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

        item {
            MonthSelectorRow(
                month = uiState.selectedMonth,
                onPrevious = viewModel::previousMonth,
                onNext = viewModel::nextMonth,
            )
        }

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
private fun RiwayatRow(
    item: TransactionItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val semantic = CelenganColors.semantic
    val isIncome = item.type == TransactionType.INCOME
    val chipBg = if (isIncome) semantic.incomeContainer else MaterialTheme.colorScheme.primaryContainer
    val chipFg = if (isIncome) semantic.onIncomeContainer else MaterialTheme.colorScheme.onPrimaryContainer
    val amountColor = if (isIncome) semantic.income else MaterialTheme.colorScheme.onSurface
    val title = item.note.ifBlank { item.categoryName }
    val subtitle = if (item.categoryArchived) "${item.categoryName} (arsip)" else item.categoryName

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(start = CelenganSpacing.Lg, end = CelenganSpacing.Xs, top = 8.dp, bottom = 8.dp),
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
