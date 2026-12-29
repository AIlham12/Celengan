package com.celengan.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.celengan.app.model.SyncStatus

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "yearMonth"]),
        Index(value = ["categoryId"]),
        Index(value = ["dateEpochDay"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val categoryId: String,
    val type: String,
    val amount: Long,
    val dateEpochDay: Long,
    val yearMonth: String,
    val note: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val syncStatus: String = SyncStatus.PENDING.name,
)
