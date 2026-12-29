package com.celengan.app.ui.beranda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.Warning
import com.celengan.app.model.BudgetAlertLevel
import com.celengan.app.model.BudgetProgress
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.celengan.app.core.designsystem.components.CelenganCard
import com.celengan.app.core.designsystem.components.CelenganCircleIconButton
import com.celengan.app.core.designsystem.components.CelenganEmptyStateCard
import com.celengan.app.core.designsystem.resolveCategoryIcon
import com.celengan.app.core.designsystem.tabularNums
import com.celengan.app.core.format.formatHeaderDate
import com.celengan.app.core.format.formatMonthName
import com.celengan.app.core.format.formatRelativeDate
import com.celengan.app.core.format.formatRupiah
import com.celengan.app.model.TransactionItem
import com.celengan.app.model.TransactionType
import java.time.LocalDate

@Composable
fun BerandaScreen(
    viewModel: BerandaViewModel,
    onOpenSettings: () -> Unit,
    onEditTransaction: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBudgets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val headerDate = remember { LocalDate.now().formatHeaderDate() }
    val semantic = CelenganColors.semantic

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = CelenganSpacing.PageMargin)
            .padding(top = CelenganSpacing.Xl, bottom = CelenganSpacing.Section),
        verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Xl),
    ) {
        // Header dengan tanggal dan tombol gerigi ke Pengaturan
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Xs)) {
                Text(
                    text = headerDate,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.app_name),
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

        // Hero Card Maroon: Sisa Uang Bulan Ini
        CelenganCard(
            containerColor = MaterialTheme.colorScheme.primary,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = semantic.accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Sisa uang bulan ini",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = semantic.accent,
                    contentColor = semantic.onAccent,
                ) {
                    Text(
                        text = uiState.currentMonth.formatMonthName(),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(CelenganSpacing.Md))
            Text(
                text = formatRupiah(uiState.balance),
                style = MaterialTheme.typography.displayMedium.tabularNums(),
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.height(CelenganSpacing.Xs))
            val subtitle = when {
                uiState.totalIncome == 0L && uiState.totalExpense == 0L ->
                    "Belum ada transaksi bulan ini"
                uiState.totalIncome > 0L ->
                    "${uiState.remainingPercent}% tersisa dari total pemasukan bulan ini"
                else ->
                    "Belum ada pemasukan tercatat bulan ini"
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.tabularNums(),
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
            )
            if (uiState.totalIncome > 0L) {
                Spacer(modifier = Modifier.height(CelenganSpacing.Md))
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
                            .fillMaxWidth(uiState.remainingPercent / 100f)
                            .clip(CircleShape)
                            .background(semantic.accent),
                    )
                }
            }
        }

        // Ringkasan Pemasukan dan Pengeluaran
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Md),
        ) {
            CelenganCard(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(semantic.incomeContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SouthWest,
                            contentDescription = null,
                            tint = semantic.onIncomeContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = "Pemasukan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(CelenganSpacing.Md))
                Text(
                    text = formatRupiah(uiState.totalIncome),
                    style = MaterialTheme.typography.titleMedium.tabularNums(),
                    color = semantic.income,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            CelenganCard(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NorthEast,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = "Pengeluaran",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(CelenganSpacing.Md))
                Text(
                    text = formatRupiah(uiState.totalExpense),
                    style = MaterialTheme.typography.titleMedium.tabularNums(),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Peringatan Anggaran (>= 80% kuning, >= 100% merah)
        if (uiState.budgetAlerts.isNotEmpty()) {
            BudgetAlertBanner(
                alert = uiState.budgetAlerts.first(),
                extraCount = uiState.budgetAlerts.size - 1,
                onCheck = onOpenBudgets,
            )
        }

        // Transaksi Terakhir
        Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Transaksi terakhir",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (uiState.recentTransactions.isNotEmpty()) {
                    TextButton(onClick = onOpenHistory) {
                        Text(
                            text = "Lihat semua",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            if (uiState.recentTransactions.isEmpty()) {
                CelenganEmptyStateCard(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    title = "Belum ada transaksi",
                    description = "Ketuk tombol + di tengah navigasi bawah untuk mencatat pemasukan atau pengeluaran.",
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(CelenganRadius.Card),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shadowElevation = 2.dp,
                ) {
                    Column {
                        uiState.recentTransactions.forEachIndexed { index, tx ->
                            RecentTransactionRow(
                                item = tx,
                                onClick = { onEditTransaction(tx.id) },
                            )
                            if (index < uiState.recentTransactions.lastIndex) {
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

@Composable
private fun RecentTransactionRow(
    item: TransactionItem,
    onClick: () -> Unit,
) {
    val semantic = CelenganColors.semantic
    val isIncome = item.type == TransactionType.INCOME
    val chipBg = if (isIncome) semantic.incomeContainer else MaterialTheme.colorScheme.primaryContainer
    val chipFg = if (isIncome) semantic.onIncomeContainer else MaterialTheme.colorScheme.onPrimaryContainer
    val amountColor = if (isIncome) semantic.income else MaterialTheme.colorScheme.onSurface
    val title = item.note.ifBlank { item.categoryName }
    val subtitle = buildString {
        append(item.categoryName)
        if (item.categoryArchived) append(" (arsip)")
        append(" • ")
        append(formatRelativeDate(item.dateEpochDay))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = CelenganSpacing.Lg, vertical = CelenganSpacing.Md),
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
    }
}

@Composable
private fun BudgetAlertBanner(
    alert: BudgetProgress,
    extraCount: Int,
    onCheck: () -> Unit,
) {
    val semantic = CelenganColors.semantic
    val isExceeded = alert.alertLevel == BudgetAlertLevel.EXCEEDED
    val containerColor = if (isExceeded) MaterialTheme.colorScheme.errorContainer else semantic.warningContainer
    val contentColor = if (isExceeded) MaterialTheme.colorScheme.onErrorContainer else semantic.onWarningContainer
    val iconBg = if (isExceeded) MaterialTheme.colorScheme.error else semantic.warning
    val iconFg = if (isExceeded) MaterialTheme.colorScheme.onError else semantic.onWarning
    val title = if (isExceeded) {
        "Anggaran ${alert.categoryName} melewati batas"
    } else {
        "Anggaran ${alert.categoryName} hampir habis"
    }
    val detail = buildString {
        append("Terpakai ${formatRupiah(alert.spentAmount)} dari ${formatRupiah(alert.limitAmount)} (${alert.usagePercent}%)")
        if (extraCount > 0) append(" • +$extraCount kategori lainnya")
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CelenganRadius.Card),
        color = containerColor,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CelenganSpacing.Lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Md),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = iconFg,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor,
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall.tabularNums(),
                    color = contentColor.copy(alpha = 0.9f),
                )
            }
            Surface(
                onClick = onCheck,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = iconBg,
            ) {
                Text(
                    text = "Cek",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}
