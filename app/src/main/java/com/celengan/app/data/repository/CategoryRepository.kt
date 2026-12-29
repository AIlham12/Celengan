package com.celengan.app.data.repository

import com.celengan.app.data.local.SeedData
import com.celengan.app.data.local.dao.CategoryDao
import com.celengan.app.data.local.entity.CategoryEntity
import com.celengan.app.data.local.entity.toDomain
import com.celengan.app.data.session.SessionManager
import com.celengan.app.model.Category
import com.celengan.app.model.SyncStatus
import com.celengan.app.model.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryRepository(
    private val categoryDao: CategoryDao,
    private val sessionManager: SessionManager,
) {
    fun observeAll(): Flow<List<Category>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            categoryDao.observeAllForUser(userId).map { list ->
                list.map(CategoryEntity::toDomain)
            }
        }

    fun observeActiveByType(type: TransactionType): Flow<List<Category>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            categoryDao.observeActiveByType(userId, type.name).map { list ->
                list.map(CategoryEntity::toDomain)
            }
        }

    suspend fun ensureDefaultCategories() {
        val userId = sessionManager.currentUserId
        if (categoryDao.countAllForUser(userId) == 0) {
            categoryDao.upsertAll(SeedData.defaultCategories(userId))
        }
    }

    suspend fun getById(id: String): Category? =
        categoryDao.getById(id, sessionManager.currentUserId)?.toDomain()

    suspend fun addCategory(
        name: String,
        type: TransactionType,
        iconName: String,
    ) {
        val now = System.currentTimeMillis()
        val colorHex = if (type == TransactionType.INCOME) "#157F4F" else "#800020"
        categoryDao.upsert(
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                userId = sessionManager.currentUserId,
                name = name.trim(),
                type = type.name,
                iconName = iconName,
                colorHex = colorHex,
                isArchived = false,
                createdAt = now,
                updatedAt = now,
                isDeleted = false,
                deletedAt = null,
                syncStatus = SyncStatus.PENDING.name,
            ),
        )
    }

    suspend fun updateCategory(
        id: String,
        name: String,
        iconName: String,
    ) {
        categoryDao.updateMeta(
            id = id,
            userId = sessionManager.currentUserId,
            name = name.trim(),
            iconName = iconName,
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun setArchived(id: String, archived: Boolean) {
        categoryDao.setArchived(
            id = id,
            userId = sessionManager.currentUserId,
            archived = archived,
            updatedAt = System.currentTimeMillis(),
        )
    }
}
