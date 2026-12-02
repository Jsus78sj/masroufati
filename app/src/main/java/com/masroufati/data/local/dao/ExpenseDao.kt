package com.masroufati.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.masroufati.data.local.entity.ExpenseEntity
import com.masroufati.data.local.entity.ExpenseWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Transaction
    @Query(
        """
        SELECT * FROM expenses
        WHERE date_epoch_day BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY date_epoch_day DESC, created_at_millis DESC
        """,
    )
    fun observeByDateRange(
        startEpochDay: Long,
        endEpochDay: Long,
    ): Flow<List<ExpenseWithCategory>>

    @Transaction
    @Query(
        """
        SELECT e.* FROM expenses e
        INNER JOIN categories c ON e.category_id = c.id
        WHERE e.date_epoch_day BETWEEN :startEpochDay AND :endEpochDay
          AND (:categoryId IS NULL OR e.category_id = :categoryId)
          AND (
              :query = ''
              OR COALESCE(e.note, '') LIKE '%' || :query || '%'
              OR c.name_ar LIKE '%' || :query || '%'
              OR c.name_en LIKE '%' || :query || '%'
          )
        ORDER BY e.date_epoch_day DESC, e.created_at_millis DESC
        """,
    )
    fun observeFiltered(
        startEpochDay: Long,
        endEpochDay: Long,
        categoryId: Long?,
        query: String,
    ): Flow<List<ExpenseWithCategory>>

    @Transaction
    @Query("SELECT * FROM expenses WHERE id = :expenseId LIMIT 1")
    suspend fun getById(expenseId: Long): ExpenseWithCategory?

    @Upsert
    suspend fun upsert(expense: ExpenseEntity): Long

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteById(expenseId: Long): Int
}
