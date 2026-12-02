package com.masroufati.data.repository

import com.masroufati.core.common.MonthDateHelper
import com.masroufati.core.model.DataErrorReason
import com.masroufati.core.model.DataResult
import com.masroufati.core.model.Expense
import com.masroufati.core.model.MonthlyOverview
import com.masroufati.data.di.IoDispatcher
import com.masroufati.data.local.dao.ExpenseDao
import com.masroufati.data.local.entity.ExpenseEntity
import com.masroufati.data.local.entity.toDomain
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class OfflineExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ExpenseRepository {

    override fun observeExpenses(
        yearMonth: YearMonth,
        categoryId: Long?,
        query: String,
    ): Flow<List<Expense>> {
        val range = MonthDateHelper.monthRange(yearMonth)
        return expenseDao
            .observeFiltered(
                startEpochDay = range.startEpochDay,
                endEpochDay = range.endEpochDayInclusive,
                categoryId = categoryId,
                query = query.trim(),
            )
            .map { rows -> rows.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override fun observeMonthlyOverview(yearMonth: YearMonth): Flow<MonthlyOverview> {
        val range = MonthDateHelper.monthRange(yearMonth)
        return expenseDao
            .observeByDateRange(
                startEpochDay = range.startEpochDay,
                endEpochDay = range.endEpochDayInclusive,
            )
            .map { rows ->
                ExpenseAggregator.buildMonthlyOverview(
                    year = yearMonth.year,
                    month = yearMonth.monthValue,
                    expenses = rows.map { it.toDomain() },
                )
            }
            .flowOn(ioDispatcher)
    }

    override suspend fun getExpenseById(expenseId: Long): DataResult<Expense> =
        withContext(ioDispatcher) {
            try {
                val found = expenseDao.getById(expenseId)?.toDomain()
                if (found != null) {
                    DataResult.Success(found)
                } else {
                    DataResult.Error(DataErrorReason.NOT_FOUND)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                DataResult.Error(DataErrorReason.STORAGE_READ)
            }
        }

    override suspend fun saveExpense(
        id: Long,
        amountMinorUnits: Long,
        categoryId: Long,
        note: String?,
        dateEpochDay: Long,
        createdAtMillis: Long,
    ): DataResult<Long> = withContext(ioDispatcher) {
        if (amountMinorUnits <= 0L || categoryId <= 0L) {
            return@withContext DataResult.Error(DataErrorReason.INVALID_INPUT)
        }
        try {
            val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }
            val entity = ExpenseEntity(
                id = id,
                amountMinorUnits = amountMinorUnits,
                categoryId = categoryId,
                note = cleanNote,
                dateEpochDay = dateEpochDay,
                createdAtMillis = createdAtMillis,
            )
            val savedId = expenseDao.upsert(entity)
            DataResult.Success(if (savedId > 0L) savedId else id)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            DataResult.Error(DataErrorReason.STORAGE_WRITE)
        }
    }

    override suspend fun deleteExpense(expenseId: Long): DataResult<Unit> =
        withContext(ioDispatcher) {
            try {
                val deleted = expenseDao.deleteById(expenseId)
                if (deleted > 0) {
                    DataResult.Success(Unit)
                } else {
                    DataResult.Error(DataErrorReason.NOT_FOUND)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                DataResult.Error(DataErrorReason.STORAGE_WRITE)
            }
        }
}
