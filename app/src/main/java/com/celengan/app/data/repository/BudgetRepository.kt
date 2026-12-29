package com.celengan.app.data.repository

import com.celengan.app.data.local.dao.BudgetDao
import com.celengan.app.data.local.entity.BudgetEntity
import com.celengan.app.data.session.SessionManager
import com.celengan.app.model.BudgetProgress
import com.celengan.app.model.SyncStatus
import com.celengan.app.model.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetRepository(
    private val budgetDao: BudgetDao,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val sessionManager: SessionManager,
) {
    fun observeProgressByMonth(yearMonth: String): Flow<List<BudgetProgress>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            combine(
                budgetDao.observeByMonth(userId, yearMonth),
                categoryRepository.observeAll(),
                transactionRepository.observeByMonth(yearMonth),
            ) { budgets, categories, transactions ->
                val categoryMap = categories.associateBy { it.id }
                val spentByCategory = transactions
                    .filter { it.type == TransactionType.EXPENSE }
                    .groupBy { it.categoryId }
                    .mapValues { (_, items) -> items.sumOf { it.amount } }

                budgets.mapNotNull { budget ->
                    val category = categoryMap[budget.categoryId] ?: return@mapNotNull null
                    BudgetProgress(
                        budgetId = budget.id,
                        categoryId = budget.categoryId,
                        categoryName = category.name,
                        categoryIconName = category.iconName,
                        yearMonth = budget.yearMonth,
                        limitAmount = budget.limitAmount,
                        spentAmount = spentByCategory[budget.categoryId] ?: 0L,
                    )
                }.sortedByDescending { it.usagePercent }
            }
        }

    suspend fun saveBudget(
        categoryId: String,
        yearMonth: String,
        limitAmount: Long,
    ) {
        val now = System.currentTimeMillis()
        val userId = sessionManager.currentUserId
        val existing = budgetDao.getByCategoryAndMonth(userId, categoryId, yearMonth)
        budgetDao.upsert(
            BudgetEntity(
                id = existing?.id ?: UUID.randomUUID().toString(),
                userId = userId,
                categoryId = categoryId,
                yearMonth = yearMonth,
                limitAmount = limitAmount,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                isDeleted = false,
                deletedAt = null,
                syncStatus = SyncStatus.PENDING.name,
            ),
        )
    }

    suspend fun deleteBudget(budgetId: String) {
        budgetDao.softDelete(
            id = budgetId,
            userId = sessionManager.currentUserId,
            deletedAt = System.currentTimeMillis(),
        )
    }
}
