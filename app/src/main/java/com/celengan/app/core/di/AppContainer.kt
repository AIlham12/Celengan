package com.celengan.app.core.di

import android.content.Context
import com.celengan.app.data.backup.BackupManager
import com.celengan.app.data.backup.CsvExporter
import com.celengan.app.data.local.CelenganDatabase
import com.celengan.app.data.preferences.SessionPreferences
import com.celengan.app.data.remote.FirebaseAuthDataSource
import com.celengan.app.data.remote.FirestoreSyncDataSource
import com.celengan.app.data.repository.AuthRepository
import com.celengan.app.data.repository.BudgetRepository
import com.celengan.app.data.repository.CategoryRepository
import com.celengan.app.data.repository.SyncRepository
import com.celengan.app.data.repository.TransactionRepository
import com.celengan.app.data.session.SessionManager
import com.celengan.app.data.sync.SyncManager

class AppContainer(context: Context) {
    val sessionManager = SessionManager()
    val sessionPreferences = SessionPreferences(context)
    val database = CelenganDatabase.create(context)

    val authDataSource = FirebaseAuthDataSource(context)
    val firestoreDataSource = FirestoreSyncDataSource(context)
    val syncManager = SyncManager(context)

    val categoryRepository = CategoryRepository(
        categoryDao = database.categoryDao(),
        sessionManager = sessionManager,
    )
    val transactionRepository = TransactionRepository(
        transactionDao = database.transactionDao(),
        sessionManager = sessionManager,
    )
    val budgetRepository = BudgetRepository(
        budgetDao = database.budgetDao(),
        categoryRepository = categoryRepository,
        transactionRepository = transactionRepository,
        sessionManager = sessionManager,
    )
    val syncRepository = SyncRepository(
        categoryDao = database.categoryDao(),
        transactionDao = database.transactionDao(),
        budgetDao = database.budgetDao(),
        firestore = firestoreDataSource,
        authDataSource = authDataSource,
        sessionPreferences = sessionPreferences,
        sessionManager = sessionManager,
    )
    val authRepository = AuthRepository(
        authDataSource = authDataSource,
        sessionManager = sessionManager,
        categoryRepository = categoryRepository,
        syncManager = syncManager,
    )
    val backupManager = BackupManager(
        context = context.applicationContext,
        categoryDao = database.categoryDao(),
        transactionDao = database.transactionDao(),
        budgetDao = database.budgetDao(),
        sessionManager = sessionManager,
    )
    val csvExporter = CsvExporter(
        context = context.applicationContext,
        transactionRepository = transactionRepository,
    )
}
