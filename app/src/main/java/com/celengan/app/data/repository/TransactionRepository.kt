package com.celengan.app.data.repository

import com.celengan.app.core.format.toYearMonthKey
import com.celengan.app.data.local.dao.TransactionDao
import com.celengan.app.data.local.dao.TransactionWithCategoryTuple
import com.celengan.app.data.local.entity.TransactionEntity
import com.celengan.app.data.session.SessionManager
import com.celengan.app.model.SyncStatus
import com.celengan.app.model.TransactionItem
import com.celengan.app.model.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val sessionManager: SessionManager,
) {
    fun observeByMonth(yearMonth: String): Flow<List<TransactionItem>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            transactionDao.observeByMonthWithCategory(userId, yearMonth).map { list ->
                list.map(TransactionWithCategoryTuple::toDomain)
            }
        }

    fun observeAll(): Flow<List<TransactionItem>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            transactionDao.observeAllWithCategory(userId).map { list ->
                list.map(TransactionWithCategoryTuple::toDomain)
            }
        }

    suspend fun getById(id: String): TransactionEntity? =
        transactionDao.getById(id, sessionManager.currentUserId)

    suspend fun saveTransaction(
        existingId: String?,
        type: TransactionType,
        amount: Long,
        categoryId: String,
        date: LocalDate,
        note: String,
    ) {
        val now = System.currentTimeMillis()
        val userId = sessionManager.currentUserId
        val existing = existingId?.let { transactionDao.getById(it, userId) }
        transactionDao.upsert(
            TransactionEntity(
                id = existing?.id ?: UUID.randomUUID().toString(),
                userId = userId,
                categoryId = categoryId,
                type = type.name,
                amount = amount,
                dateEpochDay = date.toEpochDay(),
                yearMonth = date.toYearMonthKey(),
                note = note.trim(),
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                isDeleted = false,
                deletedAt = null,
                syncStatus = SyncStatus.PENDING.name,
            ),
        )
    }

    suspend fun deleteTransaction(id: String) {
        transactionDao.softDelete(
            id = id,
            userId = sessionManager.currentUserId,
            deletedAt = System.currentTimeMillis(),
        )
    }
}

private fun TransactionWithCategoryTuple.toDomain(): TransactionItem = TransactionItem(
    id = id,
    userId = userId,
    categoryId = categoryId,
    categoryName = categoryName ?: "Kategori",
    categoryIconName = categoryIconName ?: "category",
    categoryArchived = categoryArchived ?: false,
    type = TransactionType.fromName(type),
    amount = amount,
    dateEpochDay = dateEpochDay,
    yearMonth = yearMonth,
    note = note,
)
