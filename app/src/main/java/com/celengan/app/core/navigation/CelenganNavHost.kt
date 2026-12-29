package com.celengan.app.core.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.celengan.app.CelenganApp
import com.celengan.app.ui.anggaran.AnggaranScreen
import com.celengan.app.ui.anggaran.AnggaranViewModel
import com.celengan.app.ui.auth.LoginScreen
import com.celengan.app.ui.auth.LoginViewModel
import com.celengan.app.ui.beranda.BerandaScreen
import com.celengan.app.ui.beranda.BerandaViewModel
import com.celengan.app.ui.kategori.KategoriScreen
import com.celengan.app.ui.kategori.KategoriViewModel
import com.celengan.app.ui.laporan.LaporanScreen
import com.celengan.app.ui.laporan.LaporanViewModel
import com.celengan.app.ui.pengaturan.PengaturanScreen
import com.celengan.app.ui.riwayat.RiwayatScreen
import com.celengan.app.ui.riwayat.RiwayatViewModel
import com.celengan.app.ui.transaksi.AddEditTransactionScreen
import com.celengan.app.ui.transaksi.AddEditTransactionViewModel

@Composable
fun CelenganNavHost(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as CelenganApp).container
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in CelenganRoutes.bottomBarRoutes

    val navigateTab: (String) -> Unit = remember(navController) {
        { route ->
            if (navController.currentDestination?.route != route) {
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                CelenganBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = navigateTab,
                    onAddClick = {
                        navController.navigate(CelenganRoutes.addEditTransactionRoute())
                    },
                )
            }
        },
    ) { innerPadding ->
        val pageModifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)

        NavHost(
            navController = navController,
            startDestination = CelenganRoutes.BERANDA,
            enterTransition = { EnterTransition.None },
            exitTransition = { fadeOut(animationSpec = snap()) },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { fadeOut(animationSpec = snap()) },
            sizeTransform = { null },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            composable(CelenganRoutes.BERANDA) {
                val berandaViewModel: BerandaViewModel = viewModel(
                    factory = BerandaViewModel.Factory(
                        transactionRepository = appContainer.transactionRepository,
                        budgetRepository = appContainer.budgetRepository,
                    ),
                )
                BerandaScreen(
                    viewModel = berandaViewModel,
                    onOpenSettings = {
                        navController.navigate(CelenganRoutes.PENGATURAN)
                    },
                    onEditTransaction = { txId ->
                        navController.navigate(CelenganRoutes.addEditTransactionRoute(txId))
                    },
                    onOpenHistory = {
                        navigateTab(CelenganRoutes.RIWAYAT)
                    },
                    onOpenBudgets = {
                        navigateTab(CelenganRoutes.ANGGARAN)
                    },
                    modifier = pageModifier,
                )
            }
            composable(CelenganRoutes.RIWAYAT) {
                val riwayatViewModel: RiwayatViewModel = viewModel(
                    factory = RiwayatViewModel.Factory(
                        transactionRepository = appContainer.transactionRepository,
                        categoryRepository = appContainer.categoryRepository,
                    ),
                )
                RiwayatScreen(
                    viewModel = riwayatViewModel,
                    onEditTransaction = { txId ->
                        navController.navigate(CelenganRoutes.addEditTransactionRoute(txId))
                    },
                    onOpenSettings = {
                        navController.navigate(CelenganRoutes.PENGATURAN)
                    },
                    modifier = pageModifier,
                )
            }
            composable(CelenganRoutes.ANGGARAN) {
                val anggaranViewModel: AnggaranViewModel = viewModel(
                    factory = AnggaranViewModel.Factory(
                        budgetRepository = appContainer.budgetRepository,
                        categoryRepository = appContainer.categoryRepository,
                    ),
                )
                AnggaranScreen(
                    viewModel = anggaranViewModel,
                    onOpenSettings = {
                        navController.navigate(CelenganRoutes.PENGATURAN)
                    },
                    modifier = pageModifier,
                )
            }
            composable(CelenganRoutes.LAPORAN) {
                val laporanViewModel: LaporanViewModel = viewModel(
                    factory = LaporanViewModel.Factory(
                        transactionRepository = appContainer.transactionRepository,
                    ),
                )
                LaporanScreen(
                    viewModel = laporanViewModel,
                    onOpenSettings = {
                        navController.navigate(CelenganRoutes.PENGATURAN)
                    },
                    modifier = pageModifier,
                )
            }
            composable(
                route = CelenganRoutes.TAMBAH_TRANSAKSI_PATTERN,
                arguments = listOf(
                    navArgument(CelenganRoutes.TRANSACTION_ID_ARG) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
            ) { entry ->
                val transactionId = entry.arguments?.getString(CelenganRoutes.TRANSACTION_ID_ARG)
                val formViewModel: AddEditTransactionViewModel = viewModel(
                    factory = AddEditTransactionViewModel.Factory(
                        transactionId = transactionId,
                        transactionRepository = appContainer.transactionRepository,
                        categoryRepository = appContainer.categoryRepository,
                    ),
                )
                AddEditTransactionScreen(
                    viewModel = formViewModel,
                    onBack = { navController.popBackStack() },
                    modifier = pageModifier,
                )
            }
            composable(CelenganRoutes.LOGIN) {
                val loginViewModel: LoginViewModel = viewModel(
                    factory = LoginViewModel.Factory(appContainer.authRepository),
                )
                LoginScreen(
                    viewModel = loginViewModel,
                    onAuthenticated = {
                        navController.navigate(CelenganRoutes.BERANDA) {
                            popUpTo(CelenganRoutes.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onContinueOffline = {
                        navController.navigate(CelenganRoutes.BERANDA) {
                            popUpTo(CelenganRoutes.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    modifier = pageModifier,
                )
            }
            composable(CelenganRoutes.PENGATURAN) {
                val authState by appContainer.authRepository.authState.collectAsStateWithLifecycle()
                val scope = rememberCoroutineScope()
                var isBusy by remember { mutableStateOf(false) }
                var statusMessage by remember { mutableStateOf<String?>(null) }
                var isErrorStatus by remember { mutableStateOf(false) }

                val backupLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/json"),
                ) { uri ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    scope.launch {
                        isBusy = true
                        appContainer.backupManager.exportToUri(uri).fold(
                            onSuccess = { summary ->
                                isErrorStatus = false
                                statusMessage = "Backup tersimpan: ${summary.categoriesCount} kategori, ${summary.transactionsCount} transaksi, ${summary.budgetsCount} anggaran."
                            },
                            onFailure = { error ->
                                isErrorStatus = true
                                statusMessage = error.localizedMessage ?: "Gagal menyimpan backup."
                            },
                        )
                        isBusy = false
                    }
                }

                val restoreLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument(),
                ) { uri ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    scope.launch {
                        isBusy = true
                        appContainer.backupManager.importFromUri(uri).fold(
                            onSuccess = { summary ->
                                isErrorStatus = false
                                statusMessage = "Restore selesai: ${summary.categoriesCount} kategori, ${summary.transactionsCount} transaksi, ${summary.budgetsCount} anggaran diproses."
                                if (authState.user != null) {
                                    appContainer.syncManager.enqueueOneTimeSync()
                                }
                            },
                            onFailure = { error ->
                                isErrorStatus = true
                                statusMessage = error.localizedMessage ?: "Gagal memulihkan backup."
                            },
                        )
                        isBusy = false
                    }
                }

                val csvLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("text/csv"),
                ) { uri ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    scope.launch {
                        isBusy = true
                        appContainer.csvExporter.exportToUri(uri).fold(
                            onSuccess = { count ->
                                isErrorStatus = false
                                statusMessage = "Ekspor CSV selesai: $count transaksi tersimpan."
                            },
                            onFailure = { error ->
                                isErrorStatus = true
                                statusMessage = error.localizedMessage ?: "Gagal mengekspor CSV."
                            },
                        )
                        isBusy = false
                    }
                }

                PengaturanScreen(
                    accountEmail = authState.user?.email,
                    isLoggedIn = authState.user != null,
                    isBusy = isBusy,
                    statusMessage = statusMessage,
                    isErrorStatus = isErrorStatus,
                    onDismissStatus = { statusMessage = null },
                    onBack = { navController.popBackStack() },
                    onOpenCategories = {
                        navController.navigate(CelenganRoutes.KATEGORI)
                    },
                    onOpenLogin = {
                        navController.navigate(CelenganRoutes.LOGIN)
                    },
                    onSyncNow = {
                        appContainer.syncManager.enqueueOneTimeSync()
                        Toast.makeText(
                            context,
                            "Sinkronisasi dijadwalkan di latar belakang",
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    onBackup = {
                        backupLauncher.launch("celengan-backup-${LocalDate.now()}.json")
                    },
                    onRestore = {
                        restoreLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                    onExportCsv = {
                        csvLauncher.launch("celengan-transaksi-${LocalDate.now()}.csv")
                    },
                    onSignOut = {
                        appContainer.authRepository.signOut()
                        navController.navigate(CelenganRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    modifier = pageModifier,
                )
            }
            composable(CelenganRoutes.KATEGORI) {
                val kategoriViewModel: KategoriViewModel = viewModel(
                    factory = KategoriViewModel.Factory(appContainer.categoryRepository),
                )
                KategoriScreen(
                    viewModel = kategoriViewModel,
                    onBack = { navController.popBackStack() },
                    modifier = pageModifier,
                )
            }
        }
    }
}
