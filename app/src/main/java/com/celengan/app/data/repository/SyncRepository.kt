package com.celengan.app.data.repository

import com.celengan.app.data.local.dao.BudgetDao
import com.celengan.app.data.local.dao.CategoryDao
import com.celengan.app.data.local.dao.TransactionDao
import com.celengan.app.data.preferences.SessionPreferences
import com.celengan.app.data.remote.FirebaseAuthDataSource
import com.celengan.app.data.remote.FirestoreSyncDataSource
import com.celengan.app.data.session.SessionManager

/**
 * Sinkronisasi dua arah Room <-> Cloud Firestore dengan penyelesaian konflik
 * last-write-wins berdasarkan updatedAt (epoch ms).
 */
class SyncRepository(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val firestore: FirestoreSyncDataSource,
    private val authDataSource: FirebaseAuthDataSource,
    private val sessionPreferences: SessionPreferences,
    private val sessionManager: SessionManager,
) {
    suspend fun syncNow(): Result<Unit> = runCatching {
        if (!firestore.isConfigured()) return@runCatching
        val user = authDataSource.currentUser() ?: return@runCatching
        val uid = user.uid
        if (uid == SessionManager.LOCAL_DEFAULT_USER_ID) return@runCatching

        // 1. Push perubahan lokal PENDING ke Firestore (termasuk soft delete)
        categoryDao.getPendingForUser(uid).forEach { local ->
            firestore.pushCategory(local)
            categoryDao.markSynced(local.id, uid, local.updatedAt)
        }
        transactionDao.getPendingForUser(uid).forEach { local ->
            firestore.pushTransaction(local)
            transactionDao.markSynced(local.id, uid, local.updatedAt)
        }
        budgetDao.getPendingForUser(uid).forEach { local ->
            firestore.pushBudget(local)
            budgetDao.markSynced(local.id, uid, local.updatedAt)
        }

        // 2. Pull perubahan terbaru dari Firestore (updatedAt > lastSyncedAt)
        val lastSynced = sessionPreferences.getLastSyncedAt(uid)
        var maxSeenUpdatedAt = lastSynced

        firestore.pullCategories(uid, lastSynced).forEach { remote ->
            val local = categoryDao.getByIdIncludingDeleted(remote.id, uid)
            if (local == null || remote.updatedAt > local.updatedAt) {
                categoryDao.upsert(remote)
            }
            if (remote.updatedAt > maxSeenUpdatedAt) maxSeenUpdatedAt = remote.updatedAt
        }

        firestore.pullTransactions(uid, lastSynced).forEach { remote ->
            val local = transactionDao.getByIdIncludingDeleted(remote.id, uid)
            if (local == null || remote.updatedAt > local.updatedAt) {
                transactionDao.upsert(remote)
            }
            if (remote.updatedAt > maxSeenUpdatedAt) maxSeenUpdatedAt = remote.updatedAt
        }

        firestore.pullBudgets(uid, lastSynced).forEach { remote ->
            val local = budgetDao.getByIdIncludingDeleted(remote.id, uid)
            if (local == null || remote.updatedAt > local.updatedAt) {
                budgetDao.upsert(remote)
            }
            if (remote.updatedAt > maxSeenUpdatedAt) maxSeenUpdatedAt = remote.updatedAt
        }

        // 3. Simpan penanda waktu sinkronisasi terakhir per userId
        if (maxSeenUpdatedAt > lastSynced) {
            sessionPreferences.setLastSyncedAt(uid, maxSeenUpdatedAt)
        } else if (lastSynced == 0L) {
            sessionPreferences.setLastSyncedAt(uid, System.currentTimeMillis())
        }
    }
}
