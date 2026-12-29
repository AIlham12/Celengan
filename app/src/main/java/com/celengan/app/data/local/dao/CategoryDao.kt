package com.celengan.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.celengan.app.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query(
        """
        SELECT * FROM categories
        WHERE userId = :userId AND isDeleted = 0
        ORDER BY isArchived ASC, name COLLATE NOCASE ASC
        """,
    )
    fun observeAllForUser(userId: String): Flow<List<CategoryEntity>>

    @Query(
        """
        SELECT * FROM categories
        WHERE userId = :userId AND type = :type AND isArchived = 0 AND isDeleted = 0
        ORDER BY name COLLATE NOCASE ASC
        """,
    )
    fun observeActiveByType(userId: String, type: String): Flow<List<CategoryEntity>>

    @Query(
        """
        SELECT * FROM categories
        WHERE id = :id AND userId = :userId AND isDeleted = 0
        LIMIT 1
        """,
    )
    suspend fun getById(id: String, userId: String): CategoryEntity?

    @Query("SELECT COUNT(*) FROM categories WHERE userId = :userId")
    suspend fun countAllForUser(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(categories: List<CategoryEntity>)

    @Query(
        """
        UPDATE categories
        SET isArchived = :archived, updatedAt = :updatedAt, syncStatus = 'PENDING'
        WHERE id = :id AND userId = :userId
        """,
    )
    suspend fun setArchived(id: String, userId: String, archived: Boolean, updatedAt: Long)

    @Query(
        """
        UPDATE categories
        SET name = :name, iconName = :iconName, updatedAt = :updatedAt, syncStatus = 'PENDING'
        WHERE id = :id AND userId = :userId
        """,
    )
    suspend fun updateMeta(
        id: String,
        userId: String,
        name: String,
        iconName: String,
        updatedAt: Long,
    )

    @Query("SELECT * FROM categories WHERE userId = :userId AND syncStatus = 'PENDING'")
    suspend fun getPendingForUser(userId: String): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getByIdIncludingDeleted(id: String, userId: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE userId = :userId")
    suspend fun getAllRawForUser(userId: String): List<CategoryEntity>

    @Query("UPDATE categories SET syncStatus = 'SYNCED' WHERE id = :id AND userId = :userId AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, userId: String, updatedAt: Long)
}
