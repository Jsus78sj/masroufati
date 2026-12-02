package com.masroufati.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.masroufati.data.local.dao.CategoryDao
import com.masroufati.data.local.dao.ExpenseDao
import com.masroufati.data.local.entity.CategoryEntity
import com.masroufati.data.local.entity.ExpenseEntity

@Database(
    entities = [
        CategoryEntity::class,
        ExpenseEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class MasroufatiDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        const val DB_NAME = "masroufati.db"
    }
}
