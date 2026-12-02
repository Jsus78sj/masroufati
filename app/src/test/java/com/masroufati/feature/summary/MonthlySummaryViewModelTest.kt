package com.masroufati.feature.summary

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.masroufati.core.common.MonthDateHelper
import com.masroufati.testing.FakeCategoryRepository
import com.masroufati.testing.FakeExpenseRepository
import com.masroufati.testing.FakePreferencesRepository
import com.masroufati.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MonthlySummaryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun displaysBreakdownAndNavigatesBetweenMonths() = runTest {
        val catRepo = FakeCategoryRepository()
        val expRepo = FakeExpenseRepository(catRepo)
        val prefsRepo = FakePreferencesRepository()

        val currentMonth = MonthDateHelper.currentYearMonth()
        val prevMonth = currentMonth.minusMonths(1)
        expRepo.saveExpense(0L, 8000L, 3L, "فاتورة", currentMonth.atDay(2).toEpochDay(), 1L)
        expRepo.saveExpense(0L, 2000L, 1L, "قهوة", currentMonth.atDay(3).toEpochDay(), 2L)
        expRepo.saveExpense(0L, 5000L, 2L, "وقود", prevMonth.atDay(10).toEpochDay(), 3L)

        val vm = MonthlySummaryViewModel(expRepo, prefsRepo)

        vm.uiState.test {
            assertThat(awaitItem()).isEqualTo(MonthlySummaryUiState.Loading)

            val current = awaitItem() as MonthlySummaryUiState.Content
            assertThat(current.totalMinorUnits).isEqualTo(10000L)
            assertThat(current.canStepNext).isFalse()
            assertThat(current.breakdown.first().category.id).isEqualTo(3L)
            assertThat(current.breakdown.first().percentage).isEqualTo(80)

            vm.onAction(MonthlySummaryAction.PreviousMonth)
            val previous = awaitItem() as MonthlySummaryUiState.Content
            assertThat(previous.yearMonth).isEqualTo(prevMonth)
            assertThat(previous.canStepNext).isTrue()
            assertThat(previous.totalMinorUnits).isEqualTo(5000L)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
