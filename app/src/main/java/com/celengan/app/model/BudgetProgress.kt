package com.celengan.app.model

enum class BudgetAlertLevel {
    SAFE,
    WARNING,   // >= 80% dan < 100%
    EXCEEDED,  // >= 100%
}

data class BudgetProgress(
    val budgetId: String,
    val categoryId: String,
    val categoryName: String,
    val categoryIconName: String,
    val yearMonth: String,
    val limitAmount: Long,
    val spentAmount: Long,
) {
    val remainingAmount: Long
        get() = limitAmount - spentAmount

    val usagePercent: Int
        get() = if (limitAmount > 0L) {
            ((spentAmount * 100L) / limitAmount).toInt()
        } else {
            0
        }

    val alertLevel: BudgetAlertLevel
        get() = when {
            usagePercent >= 100 -> BudgetAlertLevel.EXCEEDED
            usagePercent >= 80 -> BudgetAlertLevel.WARNING
            else -> BudgetAlertLevel.SAFE
        }
}
