package com.celengan.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.celengan.app.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query(
        """
        SELECT * FROM budgets
        WHERE userId = :userId AND yearMonth = :yearMonth AND isDeleted = 0
        """,
    )
    fun observeByMonth(userId: String, yearMonth: String): Flow<List<BudgetEntity>>

    @Query(
        """
        SELECT * FROM budgets
        WHERE userId = :userId AND categoryId = :categoryId AND yearMonth = :yearMonth
        LIMIT 1
        """,
    )
    suspend fun getByCategoryAndMonth(
        userId: String,
        categoryId: String,
        yearMonth: String,
    ): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: BudgetEntity)

    @Query(
        """
        UPDATE budgets
        SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt, syncStatus = 'PENDING'
        WHERE id = :id AND userId = :userId
        """,
    )
    suspend fun softDelete(id: String, userId: String, deletedAt: Long)

    @Query("SELECT * FROM budgets WHERE userId = :userId AND syncStatus = 'PENDING'")
    suspend fun getPendingForUser(userId: String): List<BudgetEntity>

    @Query("SELECT * FROM budgets WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getByIdIncludingDeleted(id: String, userId: String): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE userId = :userId")
    suspend fun getAllRawForUser(userId: String): List<BudgetEntity>

    @Query("UPDATE budgets SET syncStatus = 'SYNCED' WHERE id = :id AND userId = :userId AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, userId: String, updatedAt: Long)
}
