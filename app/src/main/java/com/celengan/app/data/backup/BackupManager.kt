package com.celengan.app.data.backup

import android.content.Context
import android.net.Uri
import com.celengan.app.data.local.dao.BudgetDao
import com.celengan.app.data.local.dao.CategoryDao
import com.celengan.app.data.local.dao.TransactionDao
import com.celengan.app.data.local.entity.BudgetEntity
import com.celengan.app.data.local.entity.CategoryEntity
import com.celengan.app.data.local.entity.TransactionEntity
import com.celengan.app.data.session.SessionManager
import com.celengan.app.model.SyncStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BackupSummary(
    val categoriesCount: Int,
    val transactionsCount: Int,
    val budgetsCount: Int,
)

class BackupManager(
    private val context: Context,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val sessionManager: SessionManager,
) {
    suspend fun exportToUri(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val userId = sessionManager.currentUserId
            val categories = categoryDao.getAllRawForUser(userId)
            val transactions = transactionDao.getAllRawForUser(userId)
            val budgets = budgetDao.getAllRawForUser(userId)

            val root = JSONObject().apply {
                put("app", "Celengan")
                put("version", BACKUP_VERSION)
                put("exportedAt", System.currentTimeMillis())
                put("categories", JSONArray().apply {
                    categories.forEach { cat ->
                        put(JSONObject().apply {
                            put("id", cat.id)
                            put("name", cat.name)
                            put("type", cat.type)
                            put("iconName", cat.iconName)
                            put("colorHex", cat.colorHex)
                            put("isArchived", cat.isArchived)
                            put("createdAt", cat.createdAt)
                            put("updatedAt", cat.updatedAt)
                            put("isDeleted", cat.isDeleted)
                            if (cat.deletedAt != null) put("deletedAt", cat.deletedAt) else put("deletedAt", JSONObject.NULL)
                        })
                    }
                })
                put("transactions", JSONArray().apply {
                    transactions.forEach { tx ->
                        put(JSONObject().apply {
                            put("id", tx.id)
                            put("categoryId", tx.categoryId)
                            put("type", tx.type)
                            put("amount", tx.amount)
                            put("dateEpochDay", tx.dateEpochDay)
                            put("yearMonth", tx.yearMonth)
                            put("note", tx.note)
                            put("createdAt", tx.createdAt)
                            put("updatedAt", tx.updatedAt)
                            put("isDeleted", tx.isDeleted)
                            if (tx.deletedAt != null) put("deletedAt", tx.deletedAt) else put("deletedAt", JSONObject.NULL)
                        })
                    }
                })
                put("budgets", JSONArray().apply {
                    budgets.forEach { budget ->
                        put(JSONObject().apply {
                            put("id", budget.id)
                            put("categoryId", budget.categoryId)
                            put("yearMonth", budget.yearMonth)
                            put("limitAmount", budget.limitAmount)
                            put("createdAt", budget.createdAt)
                            put("updatedAt", budget.updatedAt)
                            put("isDeleted", budget.isDeleted)
                            if (budget.deletedAt != null) put("deletedAt", budget.deletedAt) else put("deletedAt", JSONObject.NULL)
                        })
                    }
                })
            }

            val outputStream = context.contentResolver.openOutputStream(uri)
                ?: error("Tidak bisa membuka lokasi file untuk menyimpan backup.")
            outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(root.toString(2))
            }

            BackupSummary(
                categoriesCount = categories.size,
                transactionsCount = transactions.size,
                budgetsCount = budgets.size,
            )
        }
    }

    suspend fun importFromUri(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val userId = sessionManager.currentUserId
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: error("Tidak bisa membaca file backup.")
            val rawText = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(rawText)
            require(root.optString("app") == "Celengan") {
                "File ini bukan cadangan aplikasi Celengan."
            }

            var catCount = 0
            root.optJSONArray("categories")?.let { array ->
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.getString("id")
                    val remoteUpdatedAt = obj.getLong("updatedAt")
                    val local = categoryDao.getByIdIncludingDeleted(id, userId)
                    if (local == null || remoteUpdatedAt >= local.updatedAt) {
                        categoryDao.upsert(
                            CategoryEntity(
                                id = id,
                                userId = userId,
                                name = obj.getString("name"),
                                type = obj.getString("type"),
                                iconName = obj.optString("iconName", "category"),
                                colorHex = obj.optString("colorHex", "#800020"),
                                isArchived = obj.optBoolean("isArchived", false),
                                createdAt = obj.optLong("createdAt", remoteUpdatedAt),
                                updatedAt = remoteUpdatedAt,
                                isDeleted = obj.optBoolean("isDeleted", false),
                                deletedAt = obj.optNullableLong("deletedAt"),
                                syncStatus = SyncStatus.PENDING.name,
                            ),
                        )
                        catCount++
                    }
                }
            }

            var txCount = 0
            root.optJSONArray("transactions")?.let { array ->
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.getString("id")
                    val remoteUpdatedAt = obj.getLong("updatedAt")
                    val local = transactionDao.getByIdIncludingDeleted(id, userId)
                    if (local == null || remoteUpdatedAt >= local.updatedAt) {
                        transactionDao.upsert(
                            TransactionEntity(
                                id = id,
                                userId = userId,
                                categoryId = obj.getString("categoryId"),
                                type = obj.getString("type"),
                                amount = obj.getLong("amount"),
                                dateEpochDay = obj.getLong("dateEpochDay"),
                                yearMonth = obj.getString("yearMonth"),
                                note = obj.optString("note", ""),
                                createdAt = obj.optLong("createdAt", remoteUpdatedAt),
                                updatedAt = remoteUpdatedAt,
                                isDeleted = obj.optBoolean("isDeleted", false),
                                deletedAt = obj.optNullableLong("deletedAt"),
                                syncStatus = SyncStatus.PENDING.name,
                            ),
                        )
                        txCount++
                    }
                }
            }

            var budgetCount = 0
            root.optJSONArray("budgets")?.let { array ->
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.getString("id")
                    val remoteUpdatedAt = obj.getLong("updatedAt")
                    val local = budgetDao.getByIdIncludingDeleted(id, userId)
                    if (local == null || remoteUpdatedAt >= local.updatedAt) {
                        budgetDao.upsert(
                            BudgetEntity(
                                id = id,
                                userId = userId,
                                categoryId = obj.getString("categoryId"),
                                yearMonth = obj.getString("yearMonth"),
                                limitAmount = obj.getLong("limitAmount"),
                                createdAt = obj.optLong("createdAt", remoteUpdatedAt),
                                updatedAt = remoteUpdatedAt,
                                isDeleted = obj.optBoolean("isDeleted", false),
                                deletedAt = obj.optNullableLong("deletedAt"),
                                syncStatus = SyncStatus.PENDING.name,
                            ),
                        )
                        budgetCount++
                    }
                }
            }

            BackupSummary(
                categoriesCount = catCount,
                transactionsCount = txCount,
                budgetsCount = budgetCount,
            )
        }
    }

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (has(key) && !isNull(key)) optLong(key) else null

    companion object {
        private const val BACKUP_VERSION = 1
    }
}
