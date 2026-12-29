package com.celengan.app.data.local

import com.celengan.app.data.local.entity.CategoryEntity
import com.celengan.app.model.SyncStatus
import com.celengan.app.model.TransactionType
import java.util.UUID

object SeedData {
    private data class Preset(
        val name: String,
        val type: TransactionType,
        val iconName: String,
        val colorHex: String,
    )

    private val defaultPresets = listOf(
        Preset("Makan & Minum", TransactionType.EXPENSE, "restaurant", "#800020"),
        Preset("Transportasi", TransactionType.EXPENSE, "two_wheeler", "#800020"),
        Preset("Jajan & Kopi", TransactionType.EXPENSE, "local_cafe", "#800020"),
        Preset("Belanja", TransactionType.EXPENSE, "shopping_bag", "#800020"),
        Preset("Tagihan & Kost", TransactionType.EXPENSE, "receipt", "#800020"),
        Preset("Kesehatan", TransactionType.EXPENSE, "favorite", "#800020"),
        Preset("Hiburan", TransactionType.EXPENSE, "movie", "#800020"),
        Preset("Lainnya", TransactionType.EXPENSE, "category", "#800020"),
        Preset("Gaji", TransactionType.INCOME, "payments", "#157F4F"),
        Preset("Bonus", TransactionType.INCOME, "gift", "#157F4F"),
        Preset("Usaha", TransactionType.INCOME, "store", "#157F4F"),
        Preset("Lainnya", TransactionType.INCOME, "wallet", "#157F4F"),
    )

    fun defaultCategories(userId: String, now: Long = System.currentTimeMillis()): List<CategoryEntity> =
        defaultPresets.map { preset ->
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                name = preset.name,
                type = preset.type.name,
                iconName = preset.iconName,
                colorHex = preset.colorHex,
                isArchived = false,
                createdAt = now,
                updatedAt = now,
                isDeleted = false,
                deletedAt = null,
                syncStatus = SyncStatus.PENDING.name,
            )
        }
}
