package com.masroufati.data.repository

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.masroufati.core.model.DataErrorReason
import com.masroufati.core.model.DataResult
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OfflineExpenseRepositoryTest {

    @Test
    fun saveObserveAndFilterExpenses_worksOfflineAcrossMonths() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val dao = FakeExpenseDao()
        val repo = OfflineExpenseRepository(dao, dispatcher)

        val decDay = LocalDate.of(2026, 12, 3).toEpochDay()
        val novDay = LocalDate.of(2026, 11, 20).toEpochDay()

        val save1 = repo.saveExpense(
            amountMinorUnits = 4550L,
            categoryId = 1L,
            note = "غداء",
            dateEpochDay = decDay,
            createdAtMillis = 100L,
        )
        val save2 = repo.saveExpense(
            amountMinorUnits = 12000L,
            categoryId = 3L,
            note = "إنترنت",
            dateEpochDay = decDay,
            createdAtMillis = 200L,
        )
        repo.saveExpense(
            amountMinorUnits = 9000L,
            categoryId = 2L,
            note = "وقود",
            dateEpochDay = novDay,
            createdAtMillis = 50L,
        )

        assertThat(save1).isInstanceOf(DataResult.Success::class.java)
        assertThat(save2).isInstanceOf(DataResult.Success::class.java)

        repo.observeExpenses(YearMonth.of(2026, 12)).test {
            val decItems = awaitItem()
            assertThat(decItems).hasSize(2)
            assertThat(decItems.first().amountMinorUnits).isEqualTo(12000L)
            cancelAndIgnoreRemainingEvents()
        }

        repo.observeExpenses(YearMonth.of(2026, 12), categoryId = 1L, query = "غداء").test {
            val filtered = awaitItem()
            assertThat(filtered).hasSize(1)
            assertThat(filtered.single().note).isEqualTo("غداء")
            cancelAndIgnoreRemainingEvents()
        }

        repo.observeMonthlyOverview(YearMonth.of(2026, 12)).test {
            val overview = awaitItem()
            assertThat(overview.totalMinorUnits).isEqualTo(16550L)
            assertThat(overview.categoryBreakdown.first().category.id).isEqualTo(3L)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun saveExpense_rejectsNonPositiveAmount() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repo = OfflineExpenseRepository(FakeExpenseDao(), dispatcher)

        val result = repo.saveExpense(
            amountMinorUnits = 0L,
            categoryId = 1L,
            note = null,
            dateEpochDay = LocalDate.of(2026, 12, 3).toEpochDay(),
        )

        assertThat(result).isEqualTo(DataResult.Error(DataErrorReason.INVALID_INPUT))
    }

    @Test
    fun deleteExpense_removesEntryAndReturnsNotFoundIfMissing() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repo = OfflineExpenseRepository(FakeExpenseDao(), dispatcher)
        val saved = repo.saveExpense(
            amountMinorUnits = 2500L,
            categoryId = 1L,
            note = "قهوة",
            dateEpochDay = LocalDate.of(2026, 12, 3).toEpochDay(),
        ) as DataResult.Success

        assertThat(repo.deleteExpense(saved.data)).isEqualTo(DataResult.Success(Unit))
        assertThat(repo.deleteExpense(saved.data))
            .isEqualTo(DataResult.Error(DataErrorReason.NOT_FOUND))
    }
}
