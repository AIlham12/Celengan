package com.celengan.app.ui.kategori

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.celengan.app.R
import com.celengan.app.core.designsystem.AvailableCategoryIcons
import com.celengan.app.core.designsystem.CelenganColors
import com.celengan.app.core.designsystem.CelenganRadius
import com.celengan.app.core.designsystem.CelenganSpacing
import com.celengan.app.core.designsystem.components.CelenganEmptyStateCard
import com.celengan.app.core.designsystem.components.CelenganTopBar
import com.celengan.app.core.designsystem.resolveCategoryIcon
import com.celengan.app.model.Category
import com.celengan.app.model.TransactionType

@Composable
fun KategoriScreen(
    viewModel: KategoriViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFormDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var archiveTarget by remember { mutableStateOf<Category?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        CelenganTopBar(
            title = stringResource(R.string.nav_kategori),
            onBack = onBack,
            trailing = {
                Surface(
                    onClick = {
                        editingCategory = null
                        showFormDialog = true
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = 2.dp,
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
                            text = "Tambah",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = CelenganSpacing.PageMargin,
                end = CelenganSpacing.PageMargin,
                bottom = CelenganSpacing.Section,
            ),
            verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Xl),
        ) {
            item {
                CategoryTypeToggle(
                    selected = uiState.selectedType,
                    onSelect = viewModel::selectType,
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm)) {
                    Text(
                        text = "Kategori aktif (${uiState.activeCategories.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (uiState.activeCategories.isEmpty()) {
                        CelenganEmptyStateCard(
                            icon = Icons.Rounded.Category,
                            title = "Belum ada kategori aktif",
                            description = "Ketuk Tambah di kanan atas untuk membuat kategori baru.",
                        )
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(CelenganRadius.Card),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 2.dp,
                        ) {
                            Column {
                                uiState.activeCategories.forEachIndexed { index, category ->
                                    ActiveCategoryRow(
                                        category = category,
                                        onEdit = {
                                            editingCategory = category
                                            showFormDialog = true
                                        },
                                        onArchive = { archiveTarget = category },
                                    )
                                    if (index < uiState.activeCategories.lastIndex) {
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

            if (uiState.archivedCategories.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm)) {
                        Text(
                            text = "Diarsipkan (${uiState.archivedCategories.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(CelenganRadius.Card),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 2.dp,
                        ) {
                            Column {
                                uiState.archivedCategories.forEachIndexed { index, category ->
                                    ArchivedCategoryRow(
                                        category = category,
                                        onRestore = { viewModel.restoreCategory(category.id) },
                                    )
                                    if (index < uiState.archivedCategories.lastIndex) {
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

    if (showFormDialog) {
        CategoryFormDialog(
            type = uiState.selectedType,
            editingCategory = editingCategory,
            onDismiss = { showFormDialog = false },
            onSave = { name, iconName ->
                viewModel.saveCategory(
                    editingId = editingCategory?.id,
                    name = name,
                    iconName = iconName,
                )
                showFormDialog = false
            },
        )
    }

    archiveTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { archiveTarget = null },
            title = { Text("Arsipkan kategori?") },
            text = {
                Text(
                    "Kategori \"${target.name}\" akan disembunyikan dari pilihan transaksi baru. Transaksi lama tidak ikut terhapus.",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.archiveCategory(target.id)
                        archiveTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Text("Arsipkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { archiveTarget = null }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun CategoryTypeToggle(
    selected: TransactionType,
    onSelect: (TransactionType) -> Unit,
) {
    val semantic = CelenganColors.semantic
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
            TransactionType.entries.forEach { type ->
                val isSelected = selected == type
                val bg = when {
                    !isSelected -> MaterialTheme.colorScheme.surfaceContainerLow
                    type == TransactionType.INCOME -> semantic.income
                    else -> MaterialTheme.colorScheme.primary
                }
                val fg = when {
                    !isSelected -> MaterialTheme.colorScheme.onSurfaceVariant
                    type == TransactionType.INCOME -> semantic.onIncome
                    else -> MaterialTheme.colorScheme.onPrimary
                }
                Surface(
                    onClick = { onSelect(type) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    color = bg,
                    contentColor = fg,
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveCategoryRow(
    category: Category,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
) {
    val semantic = CelenganColors.semantic
    val chipBg = if (category.type == TransactionType.INCOME) {
        semantic.incomeContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val chipFg = if (category.type == TransactionType.INCOME) {
        semantic.onIncomeContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(start = CelenganSpacing.Lg, end = CelenganSpacing.Sm, top = 6.dp, bottom = 6.dp),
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
                imageVector = resolveCategoryIcon(category.iconName),
                contentDescription = null,
                tint = chipFg,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = category.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onEdit) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Ubah ${category.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onArchive) {
            Icon(
                imageVector = Icons.Rounded.Archive,
                contentDescription = "Arsipkan ${category.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ArchivedCategoryRow(
    category: Category,
    onRestore: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(horizontal = CelenganSpacing.Lg, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Md),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = resolveCategoryIcon(category.iconName),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = category.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Surface(
            onClick = onRestore,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Unarchive,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Pulihkan",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun CategoryFormDialog(
    type: TransactionType,
    editingCategory: Category?,
    onDismiss: () -> Unit,
    onSave: (name: String, iconName: String) -> Unit,
) {
    var name by remember { mutableStateOf(editingCategory?.name ?: "") }
    var selectedIcon by remember {
        mutableStateOf(
            editingCategory?.iconName
                ?: if (type == TransactionType.INCOME) "payments" else "restaurant",
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (editingCategory == null) "Tambah kategori ${type.label.lowercase()}"
                else "Ubah kategori",
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Md)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        validationError = null
                    },
                    label = { Text("Nama kategori") },
                    singleLine = true,
                    isError = validationError != null,
                    supportingText = validationError?.let { msg -> { Text(msg) } },
                    shape = RoundedCornerShape(CelenganRadius.Input),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "Pilih ikon",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(AvailableCategoryIcons) { option ->
                        val isSelected = selectedIcon == option.key
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primaryContainer,
                                )
                                .clickable { selectedIcon = option.key },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.label,
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        validationError = "Nama kategori wajib diisi."
                    } else {
                        onSave(trimmed, selectedIcon)
                    }
                },
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}
