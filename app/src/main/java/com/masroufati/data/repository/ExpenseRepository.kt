package com.masroufati.data.repository

import com.masroufati.core.model.DataResult
import com.masroufati.core.model.Expense
import com.masroufati.core.model.MonthlyOverview
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeExpenses(
        yearMonth: YearMonth,
        categoryId: Long? = null,
        query: String = "",
    ): Flow<List<Expense>>

    fun observeMonthlyOverview(yearMonth: YearMonth): Flow<MonthlyOverview>

    suspend fun getExpenseById(expenseId: Long): DataResult<Expense>

    suspend fun saveExpense(
        id: Long = 0L,
        amountMinorUnits: Long,
        categoryId: Long,
        note: String?,
        dateEpochDay: Long,
        createdAtMillis: Long = System.currentTimeMillis(),
    ): DataResult<Long>

    suspend fun deleteExpense(expenseId: Long): DataResult<Unit>
}
