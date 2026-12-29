package com.celengan.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.celengan.app.model.Category
import com.celengan.app.model.SyncStatus
import com.celengan.app.model.TransactionType

@Entity(
    tableName = "categories",
    indices = [Index(value = ["userId"])],
)
data class CategoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val type: String,
    val iconName: String,
    val colorHex: String,
    val isArchived: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val syncStatus: String = SyncStatus.PENDING.name,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    userId = userId,
    name = name,
    type = TransactionType.fromName(type),
    iconName = iconName,
    colorHex = colorHex,
    isArchived = isArchived,
)
