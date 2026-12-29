package com.celengan.app.model

data class Category(
    val id: String,
    val userId: String,
    val name: String,
    val type: TransactionType,
    val iconName: String,
    val colorHex: String,
    val isArchived: Boolean,
)
