package com.celengan.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.celengan.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

data class TransactionWithCategoryTuple(
    val id: String,
    val userId: String,
    val categoryId: String,
    val categoryName: String?,
    val categoryIconName: String?,
    val categoryArchived: Boolean?,
    val type: String,
    val amount: Long,
    val dateEpochDay: Long,
    val yearMonth: String,
    val note: String,
)

@Dao
interface TransactionDao {
    @Query(
        """
        SELECT
            t.id,
            t.userId,
            t.categoryId,
            c.name AS categoryName,
            c.iconName AS categoryIconName,
            c.isArchived AS categoryArchived,
            t.type,
            t.amount,
            t.dateEpochDay,
            t.yearMonth,
            t.note
        FROM transactions t
        LEFT JOIN categories c ON c.id = t.categoryId AND c.userId = t.userId
        WHERE t.userId = :userId AND t.isDeleted = 0
        ORDER BY t.dateEpochDay DESC, t.createdAt DESC
        """,
    )
    fun observeAllWithCategory(userId: String): Flow<List<TransactionWithCategoryTuple>>

    @Query(
        """
        SELECT
            t.id,
            t.userId,
            t.categoryId,
            c.name AS categoryName,
            c.iconName AS categoryIconName,
            c.isArchived AS categoryArchived,
            t.type,
            t.amount,
            t.dateEpochDay,
            t.yearMonth,
            t.note
        FROM transactions t
        LEFT JOIN categories c ON c.id = t.categoryId AND c.userId = t.userId
        WHERE t.userId = :userId AND t.yearMonth = :yearMonth AND t.isDeleted = 0
        ORDER BY t.dateEpochDay DESC, t.createdAt DESC
        """,
    )
    fun observeByMonthWithCategory(
        userId: String,
        yearMonth: String,
    ): Flow<List<TransactionWithCategoryTuple>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE id = :id AND userId = :userId AND isDeleted = 0
        LIMIT 1
        """,
    )
    suspend fun getById(id: String, userId: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity)

    @Query(
        """
        UPDATE transactions
        SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, syncStatus = 'PENDING'
        WHERE id = :id AND userId = :userId
        """,
    )
    suspend fun softDelete(id: String, userId: String, deletedAt: Long)

    @Query("SELECT * FROM transactions WHERE userId = :userId AND syncStatus = 'PENDING'")
    suspend fun getPendingForUser(userId: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getByIdIncludingDeleted(id: String, userId: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE userId = :userId")
    suspend fun getAllRawForUser(userId: String): List<TransactionEntity>

    @Query("UPDATE transactions SET syncStatus = 'SYNCED' WHERE id = :id AND userId = :userId AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, userId: String, updatedAt: Long)
}
