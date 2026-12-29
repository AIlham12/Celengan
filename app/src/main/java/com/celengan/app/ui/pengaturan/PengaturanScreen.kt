package com.celengan.app.ui.pengaturan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.celengan.app.R
import com.celengan.app.core.designsystem.CelenganColors
import com.celengan.app.core.designsystem.CelenganRadius
import com.celengan.app.core.designsystem.CelenganSpacing
import com.celengan.app.core.designsystem.components.CelenganCard
import com.celengan.app.core.designsystem.components.CelenganTopBar

@Composable
fun PengaturanScreen(
    accountEmail: String?,
    isLoggedIn: Boolean,
    isBusy: Boolean = false,
    statusMessage: String? = null,
    isErrorStatus: Boolean = false,
    onDismissStatus: () -> Unit = {},
    onBack: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenLogin: () -> Unit,
    onSyncNow: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onExportCsv: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = CelenganColors.semantic
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showRestoreConfirm by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        CelenganTopBar(
            title = stringResource(R.string.nav_pengaturan),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CelenganSpacing.PageMargin)
                .padding(bottom = CelenganSpacing.Section),
            verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Xl),
        ) {
            // Kartu Akun Aktif
            CelenganCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CelenganSpacing.Md),
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isLoggedIn) "Akun Firebase" else "Mode lokal offline",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = accountEmail ?: "Masuk untuk sinkronisasi antar perangkat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (isLoggedIn) semantic.incomeContainer else semantic.accent.copy(alpha = 0.25f),
                        contentColor = if (isLoggedIn) semantic.onIncomeContainer else semantic.onAccent,
                    ) {
                        Text(
                            text = if (isLoggedIn) "Aktif" else "Lokal",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm)) {
                Text(
                    text = "Akun & pencatatan",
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
                        SettingsRow(
                            icon = Icons.Rounded.Category,
                            iconBackground = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            title = "Kelola kategori",
                            subtitle = "Tambah, ubah, atau arsipkan kategori",
                            onClick = onOpenCategories,
                        )
                        if (isLoggedIn) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = CelenganSpacing.Lg),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                            SettingsRow(
                                icon = Icons.Rounded.Sync,
                                iconBackground = semantic.incomeContainer,
                                iconTint = semantic.onIncomeContainer,
                                title = "Sinkronkan sekarang",
                                subtitle = "Kirim & ambil data terbaru lewat WorkManager",
                                onClick = onSyncNow,
                            )
                        } else {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = CelenganSpacing.Lg),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                            SettingsRow(
                                icon = Icons.AutoMirrored.Rounded.Login,
                                iconBackground = semantic.incomeContainer,
                                iconTint = semantic.onIncomeContainer,
                                title = "Masuk / Daftar akun",
                                subtitle = "Aktifkan sinkronisasi Cloud Firestore",
                                onClick = onOpenLogin,
                            )
                        }
                    }
                }
            }

            statusMessage?.let { msg ->
                Surface(
                    onClick = onDismissStatus,
                    shape = RoundedCornerShape(CelenganRadius.Card),
                    color = if (isErrorStatus) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        semantic.incomeContainer
                    },
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isErrorStatus) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            semantic.onIncomeContainer
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(CelenganSpacing.Md),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(CelenganSpacing.Sm)) {
                Text(
                    text = "Data & cadangan",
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
                        SettingsRow(
                            icon = Icons.Rounded.CloudUpload,
                            iconBackground = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            title = "Backup",
                            subtitle = if (isBusy) "Memproses..." else "Simpan salinan data ke file JSON",
                            onClick = { if (!isBusy) onBackup() },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = CelenganSpacing.Lg),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        SettingsRow(
                            icon = Icons.Rounded.CloudDownload,
                            iconBackground = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            title = "Restore",
                            subtitle = "Pulihkan data dari file backup JSON",
                            onClick = { if (!isBusy) showRestoreConfirm = true },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = CelenganSpacing.Lg),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        SettingsRow(
                            icon = Icons.Rounded.TableView,
                            iconBackground = semantic.incomeContainer,
                            iconTint = semantic.onIncomeContainer,
                            title = "Ekspor CSV",
                            subtitle = "Simpan daftar transaksi untuk Excel / Sheets",
                            onClick = { if (!isBusy) onExportCsv() },
                        )
                    }
                }
            }

            if (isLoggedIn) {
                Spacer(modifier = Modifier.height(CelenganSpacing.Sm))
                Surface(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.size(CelenganSpacing.Sm))
                        Text(
                            text = "Keluar akun",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }

    if (showRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = false },
            title = { Text("Pulihkan dari backup?") },
            text = {
                Text("Data dari file JSON akan digabung ke akun aktif. Jika ada ID yang sama, perubahan dengan waktu terbaru akan dipertahankan.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreConfirm = false
                        onRestore()
                    },
                ) {
                    Text("Pilih file")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = false }) {
                    Text("Batal")
                }
            },
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari akun?") },
            text = {
                Text("Data akun tetap tersimpan aman di perangkat dan cloud. Anda bisa masuk kembali kapan saja.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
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
                .background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
