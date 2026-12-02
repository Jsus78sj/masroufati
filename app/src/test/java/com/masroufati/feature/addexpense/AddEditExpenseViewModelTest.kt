package com.masroufati.feature.addexpense

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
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
class AddEditExpenseViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun save_rejectsInvalidAmountAndPersistsValidArabicDigitAmount() = runTest {
        val catRepo = FakeCategoryRepository()
        val expRepo = FakeExpenseRepository(catRepo)
        val prefsRepo = FakePreferencesRepository()

        val vm = AddEditExpenseViewModel(SavedStateHandle(), expRepo, catRepo, prefsRepo)
        vm.initialize(null)
        advanceUntilIdle()

        vm.onAction(AddEditExpenseAction.UpdateAmount("0"))
        vm.onAction(AddEditExpenseAction.Save)
        assertThat(vm.uiState.value.fieldError).isEqualTo(AddExpenseFieldError.INVALID_AMOUNT)

        vm.events.test {
            vm.onAction(AddEditExpenseAction.UpdateAmount("٤٥٫٥"))
            vm.onAction(AddEditExpenseAction.UpdateNote("غداء"))
            vm.onAction(AddEditExpenseAction.Save)
            advanceUntilIdle()

            assertThat(awaitItem()).isEqualTo(AddEditExpenseEvent.Saved)
            assertThat(expRepo.expensesFlow.value).hasSize(1)
            assertThat(expRepo.expensesFlow.value.single().amountMinorUnits).isEqualTo(4550L)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun savedStateHandle_restoresDraftAfterProcessDeath() = runTest {
        val handle = SavedStateHandle(
            mapOf(
                "draft_amount" to "75.25",
                "draft_note" to "مواصلات",
                "draft_category_id" to 2L,
            ),
        )
        val catRepo = FakeCategoryRepository()
        val expRepo = FakeExpenseRepository(catRepo)
        val prefsRepo = FakePreferencesRepository()

        val vm = AddEditExpenseViewModel(handle, expRepo, catRepo, prefsRepo)
        vm.initialize(null)
        advanceUntilIdle()

        assertThat(vm.uiState.value.amountInput).isEqualTo("75.25")
        assertThat(vm.uiState.value.noteInput).isEqualTo("مواصلات")
        assertThat(vm.uiState.value.selectedCategoryId).isEqualTo(2L)
    }
}
