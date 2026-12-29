package com.celengan.app.model

data class TransactionItem(
    val id: String,
    val userId: String,
    val categoryId: String,
    val categoryName: String,
    val categoryIconName: String,
    val categoryArchived: Boolean,
    val type: TransactionType,
    val amount: Long,
    val dateEpochDay: Long,
    val yearMonth: String,
    val note: String,
)
