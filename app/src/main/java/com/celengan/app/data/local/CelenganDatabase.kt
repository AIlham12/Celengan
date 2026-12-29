package com.celengan.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.celengan.app.data.local.dao.BudgetDao
import com.celengan.app.data.local.dao.CategoryDao
import com.celengan.app.data.local.dao.TransactionDao
import com.celengan.app.data.local.entity.BudgetEntity
import com.celengan.app.data.local.entity.CategoryEntity
import com.celengan.app.data.local.entity.TransactionEntity

@Database(
    entities = [
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class CelenganDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        private const val DATABASE_NAME = "celengan.db"

        fun create(context: Context): CelenganDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                CelenganDatabase::class.java,
                DATABASE_NAME,
            ).build()
    }
}
