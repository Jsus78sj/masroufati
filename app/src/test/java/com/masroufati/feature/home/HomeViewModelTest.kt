package com.masroufati.feature.home

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.masroufati.core.common.MonthDateHelper
import com.masroufati.testing.FakeCategoryRepository
import com.masroufati.testing.FakeExpenseRepository
import com.masroufati.testing.FakePreferencesRepository
import com.masroufati.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun emitsLoadingThenContent_andSupportsCategoryAndSearchFiltering() = runTest {
        val catRepo = FakeCategoryRepository()
        val expRepo = FakeExpenseRepository(catRepo)
        val prefsRepo = FakePreferencesRepository()
        val today = MonthDateHelper.todayEpochDay()

        expRepo.saveExpense(0L, 4500L, 1L, "غداء", today, 100L)
        expRepo.saveExpense(0L, 12000L, 3L, "إنترنت", today, 200L)

        val vm = HomeViewModel(SavedStateHandle(), expRepo, catRepo, prefsRepo)

        vm.uiState.test {
            assertThat(awaitItem()).isEqualTo(HomeUiState.Loading)

            val content = awaitItem() as HomeUiState.Content
            assertThat(content.monthlyTotalMinorUnits).isEqualTo(16500L)
            assertThat(content.dayGroups).hasSize(1)
            assertThat(content.dayGroups.first().expenses).hasSize(2)

            vm.onAction(HomeAction.SelectCategory(1L))
            val filteredByCat = awaitItem() as HomeUiState.Content
            assertThat(filteredByCat.dayGroups.first().expenses).hasSize(1)
            assertThat(filteredByCat.dayGroups.first().expenses.first().note).isEqualTo("غداء")

            vm.onAction(HomeAction.UpdateSearchQuery("غير موجود"))
            val emptySearch = awaitItem() as HomeUiState.Content
            assertThat(emptySearch.dayGroups).isEmpty()
            assertThat(emptySearch.hasActiveFilters).isTrue()

            vm.onAction(HomeAction.ClearFilters)
            val restored = awaitItem() as HomeUiState.Content
            assertThat(restored.dayGroups.first().expenses).hasSize(2)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun errorStateRecoversOnRetry() = runTest {
        val catRepo = FakeCategoryRepository()
        val expRepo = FakeExpenseRepository(catRepo).apply { shouldFailObserve = true }
        val prefsRepo = FakePreferencesRepository()

        val vm = HomeViewModel(SavedStateHandle(), expRepo, catRepo, prefsRepo)

        vm.uiState.test {
            assertThat(awaitItem()).isEqualTo(HomeUiState.Loading)
            assertThat(awaitItem()).isInstanceOf(HomeUiState.Error::class.java)

            expRepo.shouldFailObserve = false
            vm.onAction(HomeAction.Retry)
            val recovered = awaitItem() as HomeUiState.Content
            assertThat(recovered.dayGroups).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun deleteAndUndo_restoresExpense() = runTest {
        val catRepo = FakeCategoryRepository()
        val expRepo = FakeExpenseRepository(catRepo)
        val prefsRepo = FakePreferencesRepository()
        val today = MonthDateHelper.todayEpochDay()
        expRepo.saveExpense(0L, 3000L, 1L, "قهوة", today, 100L)

        val vm = HomeViewModel(SavedStateHandle(), expRepo, catRepo, prefsRepo)
        val expense = expRepo.expensesFlow.value.single()

        vm.onAction(HomeAction.DeleteExpense(expense))
        advanceUntilIdle()
        assertThat(expRepo.expensesFlow.value).isEmpty()

        vm.onAction(HomeAction.UndoDelete)
        advanceUntilIdle()
        assertThat(expRepo.expensesFlow.value).hasSize(1)
        assertThat(expRepo.expensesFlow.value.single().amountMinorUnits).isEqualTo(3000L)
    }
}
