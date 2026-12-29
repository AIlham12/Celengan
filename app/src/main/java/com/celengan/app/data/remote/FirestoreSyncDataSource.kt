package com.celengan.app.data.remote

import android.content.Context
import com.celengan.app.data.local.entity.BudgetEntity
import com.celengan.app.data.local.entity.CategoryEntity
import com.celengan.app.data.local.entity.TransactionEntity
import com.celengan.app.model.SyncStatus
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreSyncDataSource(private val context: Context) {

    fun isConfigured(): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    private fun userDoc(uid: String) =
        FirebaseFirestore.getInstance().collection("users").document(uid)

    suspend fun pushCategory(entity: CategoryEntity) {
        val data = hashMapOf(
            "id" to entity.id,
            "userId" to entity.userId,
            "name" to entity.name,
            "type" to entity.type,
            "iconName" to entity.iconName,
            "colorHex" to entity.colorHex,
            "isArchived" to entity.isArchived,
            "createdAt" to entity.createdAt,
            "updatedAt" to entity.updatedAt,
            "isDeleted" to entity.isDeleted,
            "deletedAt" to entity.deletedAt,
        )
        userDoc(entity.userId).collection("categories").document(entity.id).set(data).await()
    }

    suspend fun pushTransaction(entity: TransactionEntity) {
        val data = hashMapOf(
            "id" to entity.id,
            "userId" to entity.userId,
            "categoryId" to entity.categoryId,
            "type" to entity.type,
            "amount" to entity.amount,
            "dateEpochDay" to entity.dateEpochDay,
            "yearMonth" to entity.yearMonth,
            "note" to entity.note,
            "createdAt" to entity.createdAt,
            "updatedAt" to entity.updatedAt,
            "isDeleted" to entity.isDeleted,
            "deletedAt" to entity.deletedAt,
        )
        userDoc(entity.userId).collection("transactions").document(entity.id).set(data).await()
    }

    suspend fun pushBudget(entity: BudgetEntity) {
        val data = hashMapOf(
            "id" to entity.id,
            "userId" to entity.userId,
            "categoryId" to entity.categoryId,
            "yearMonth" to entity.yearMonth,
            "limitAmount" to entity.limitAmount,
            "createdAt" to entity.createdAt,
            "updatedAt" to entity.updatedAt,
            "isDeleted" to entity.isDeleted,
            "deletedAt" to entity.deletedAt,
        )
        userDoc(entity.userId).collection("budgets").document(entity.id).set(data).await()
    }

    suspend fun pullCategories(uid: String, sinceUpdatedAt: Long): List<CategoryEntity> =
        userDoc(uid).collection("categories")
            .whereGreaterThan("updatedAt", sinceUpdatedAt)
            .get()
            .await()
            .documents
            .mapNotNull { it.toCategoryEntity() }

    suspend fun pullTransactions(uid: String, sinceUpdatedAt: Long): List<TransactionEntity> =
        userDoc(uid).collection("transactions")
            .whereGreaterThan("updatedAt", sinceUpdatedAt)
            .get()
            .await()
            .documents
            .mapNotNull { it.toTransactionEntity() }

    suspend fun pullBudgets(uid: String, sinceUpdatedAt: Long): List<BudgetEntity> =
        userDoc(uid).collection("budgets")
            .whereGreaterThan("updatedAt", sinceUpdatedAt)
            .get()
            .await()
            .documents
            .mapNotNull { it.toBudgetEntity() }

    private fun DocumentSnapshot.toCategoryEntity(): CategoryEntity? {
        val id = getString("id") ?: return null
        val userId = getString("userId") ?: return null
        val name = getString("name") ?: return null
        val type = getString("type") ?: return null
        val iconName = getString("iconName") ?: "category"
        val colorHex = getString("colorHex") ?: "#800020"
        val isArchived = getBoolean("isArchived") ?: false
        val createdAt = getLong("createdAt") ?: 0L
        val updatedAt = getLong("updatedAt") ?: return null
        val isDeleted = getBoolean("isDeleted") ?: false
        val deletedAt = getLong("deletedAt")
        return CategoryEntity(
            id = id,
            userId = userId,
            name = name,
            type = type,
            iconName = iconName,
            colorHex = colorHex,
            isArchived = isArchived,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isDeleted = isDeleted,
            deletedAt = deletedAt,
            syncStatus = SyncStatus.SYNCED.name,
        )
    }

    private fun DocumentSnapshot.toTransactionEntity(): TransactionEntity? {
        val id = getString("id") ?: return null
        val userId = getString("userId") ?: return null
        val categoryId = getString("categoryId") ?: return null
        val type = getString("type") ?: return null
        val amount = getLong("amount") ?: return null
        val dateEpochDay = getLong("dateEpochDay") ?: return null
        val yearMonth = getString("yearMonth") ?: return null
        val note = getString("note") ?: ""
        val createdAt = getLong("createdAt") ?: 0L
        val updatedAt = getLong("updatedAt") ?: return null
        val isDeleted = getBoolean("isDeleted") ?: false
        val deletedAt = getLong("deletedAt")
        return TransactionEntity(
            id = id,
            userId = userId,
            categoryId = categoryId,
            type = type,
            amount = amount,
            dateEpochDay = dateEpochDay,
            yearMonth = yearMonth,
            note = note,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isDeleted = isDeleted,
            deletedAt = deletedAt,
            syncStatus = SyncStatus.SYNCED.name,
        )
    }

    private fun DocumentSnapshot.toBudgetEntity(): BudgetEntity? {
        val id = getString("id") ?: return null
        val userId = getString("userId") ?: return null
        val categoryId = getString("categoryId") ?: return null
        val yearMonth = getString("yearMonth") ?: return null
        val limitAmount = getLong("limitAmount") ?: return null
        val createdAt = getLong("createdAt") ?: 0L
        val updatedAt = getLong("updatedAt") ?: return null
        val isDeleted = getBoolean("isDeleted") ?: false
        val deletedAt = getLong("deletedAt")
        return BudgetEntity(
            id = id,
            userId = userId,
            categoryId = categoryId,
            yearMonth = yearMonth,
            limitAmount = limitAmount,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isDeleted = isDeleted,
            deletedAt = deletedAt,
            syncStatus = SyncStatus.SYNCED.name,
        )
    }
}
