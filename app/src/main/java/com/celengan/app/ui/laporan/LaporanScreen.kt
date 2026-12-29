package com.celengan.app.ui.laporan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.celengan.app.R
import com.celengan.app.core.designsystem.CelenganColors
import com.celengan.app.core.designsystem.CelenganSpacing
import com.celengan.app.core.designsystem.CreamSurfaceLow
import com.celengan.app.core.designsystem.IncomeGreen
import com.celengan.app.core.designsystem.MaroonPrimary
import com.celengan.app.core.designsystem.MutedOnSurfaceVariant
import com.celengan.app.core.designsystem.WarmGoldAccent
import com.celengan.app.core.designsystem.WarningAmber
import com.celengan.app.core.designsystem.components.CelenganCard
import com.celengan.app.core.designsystem.components.CelenganCircleIconButton
import com.celengan.app.core.designsystem.components.CelenganEmptyStateCard
import com.celengan.app.core.designsystem.components.MonthSelectorRow
import com.celengan.app.core.designsystem.tabularNums
import com.celengan.app.core.format.formatMonthName
import com.celengan.app.core.format.formatRupiah

private val ChartPalette = listOf(
    MaroonPrimary,
    WarmGoldAccent,
    WarningAmber,
    IncomeGreen,
    MutedOnSurfaceVariant,
    Color(0xFFB54B65),
)

@Composable
fun LaporanScreen(
    viewModel: LaporanViewModel,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val semantic = CelenganColors.semantic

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
                        text = "Analisis bulanan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Laporan",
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
            val isSurplus = uiState.netBalance >= 0L
            val badgeBg = if (isSurplus) semantic.incomeContainer else MaterialTheme.colorScheme.errorContainer
            val badgeFg = if (isSurplus) semantic.onIncomeContainer else MaterialTheme.colorScheme.onErrorContainer
            val badgeLabel = if (isSurplus) {
                "Surplus ${formatRupiah(uiState.netBalance)}"
            } else {
                "Defisit ${formatRupiah(uiState.netBalance)}"
            }
            Surface(
                shape = CircleShape,
                color = badgeBg,
                contentColor = badgeFg,
            ) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelMedium.tabularNums(),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }

        // Grafik Donat Pengeluaran per Kategori
        item {
            if (uiState.expenseBreakdown.isEmpty()) {
                CelenganEmptyStateCard(
                    icon = Icons.Rounded.BarChart,
                    title = "Belum ada pengeluaran",
                    description = "Catat pengeluaran pada bulan ini untuk melihat grafik per kategori.",
                )
            } else {
                CelenganCard {
                    Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Xl)) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Pengeluaran per kategori",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Distribusi belanja bulan ${uiState.selectedMonth.formatMonthName()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            DonutChart(
                                items = uiState.expenseBreakdown,
                                total = uiState.totalExpense,
                                modifier = Modifier.size(188.dp),
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Total keluar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = formatRupiah(uiState.totalExpense),
                                    style = MaterialTheme.typography.titleMedium.tabularNums(),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Md)) {
                            uiState.expenseBreakdown.forEachIndexed { index, item ->
                                val color = ChartPalette[index % ChartPalette.size]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(color),
                                        )
                                        Text(
                                            text = "${item.categoryName} (${item.percent}%)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Text(
                                        text = formatRupiah(item.amount),
                                        style = MaterialTheme.typography.titleSmall.tabularNums(),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Perbandingan dengan Bulan Lalu
        item {
            CelenganCard {
                Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Lg)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Perbandingan dengan bulan lalu",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${uiState.selectedMonth.formatMonthName()} dibanding ${uiState.previousMonth.formatMonthName()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    ComparisonMetricBlock(
                        label = "Pengeluaran",
                        currentLabel = uiState.selectedMonth.formatMonthName(),
                        previousLabel = uiState.previousMonth.formatMonthName(),
                        currentAmount = uiState.totalExpense,
                        previousAmount = uiState.prevExpense,
                        currentColor = MaterialTheme.colorScheme.primary,
                    )

                    ComparisonMetricBlock(
                        label = "Pemasukan",
                        currentLabel = uiState.selectedMonth.formatMonthName(),
                        previousLabel = uiState.previousMonth.formatMonthName(),
                        currentAmount = uiState.totalIncome,
                        previousAmount = uiState.prevIncome,
                        currentColor = semantic.income,
                    )
                }
            }
        }
    }
}

@Composable
private fun DonutChart(
    items: List<CategoryBreakdownItem>,
    total: Long,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 26.dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)

        drawArc(
            color = CreamSurfaceLow,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = stroke,
        )

        if (total <= 0L) return@Canvas

        var startAngle = -90f
        items.forEachIndexed { index, item ->
            val sweep = (item.amount.toFloat() / total.toFloat()) * 360f
            drawArc(
                color = ChartPalette[index % ChartPalette.size],
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                style = stroke,
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun ComparisonMetricBlock(
    label: String,
    currentLabel: String,
    previousLabel: String,
    currentAmount: Long,
    previousAmount: Long,
    currentColor: Color,
) {
    val maxVal = maxOf(currentAmount, previousAmount, 1L)
    val diff = currentAmount - previousAmount
    val diffText = when {
        previousAmount == 0L && currentAmount == 0L -> "Belum ada data"
        diff == 0L -> "Sama dengan bulan lalu"
        else -> formatRupiah(diff, showSign = true)
    }

    Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = diffText,
                style = MaterialTheme.typography.labelSmall.tabularNums(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ComparisonBar(
            monthLabel = currentLabel,
            amount = currentAmount,
            fraction = (currentAmount.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f),
            barColor = currentColor,
        )
        ComparisonBar(
            monthLabel = previousLabel,
            amount = previousAmount,
            fraction = (previousAmount.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f),
            barColor = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
private fun ComparisonBar(
    monthLabel: String,
    amount: Long,
    fraction: Float,
    barColor: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = formatRupiah(amount),
                style = MaterialTheme.typography.bodySmall.tabularNums(),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .clip(CircleShape)
                        .background(barColor),
                )
            }
        }
    }
}
