package com.masroufati.feature.settings

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.masroufati.core.model.AppLanguage
import com.masroufati.core.model.ThemeMode
import com.masroufati.testing.FakeCategoryRepository
import com.masroufati.testing.FakePreferencesRepository
import com.masroufati.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun updatesPreferencesAndManagesCustomCategories() = runTest {
        val prefsRepo = FakePreferencesRepository()
        val catRepo = FakeCategoryRepository()
        val vm = SettingsViewModel(prefsRepo, catRepo)
        advanceUntilIdle()

        vm.onAction(SettingsAction.SelectCurrency("YER"))
        vm.onAction(SettingsAction.SelectTheme(ThemeMode.DARK))
        advanceUntilIdle()

        assertThat(vm.uiState.value.preferences.currencyCode).isEqualTo("YER")
        assertThat(vm.uiState.value.preferences.themeMode).isEqualTo(ThemeMode.DARK)

        vm.events.test {
            vm.onAction(SettingsAction.SelectLanguage(AppLanguage.ENGLISH))
            advanceUntilIdle()
            assertThat(awaitItem()).isEqualTo(SettingsEvent.ApplyAppLocale("en"))
            cancelAndIgnoreRemainingEvents()
        }

        vm.onAction(SettingsAction.OpenAddCategoryDialog)
        vm.onAction(SettingsAction.ConfirmAddCategory)
        assertThat(vm.uiState.value.error).isEqualTo(SettingsErrorType.CATEGORY_NAME_EMPTY)

        vm.onAction(SettingsAction.UpdateNewCategoryNameAr("تعليم"))
        vm.onAction(SettingsAction.UpdateNewCategoryNameEn("Education"))
        vm.onAction(SettingsAction.ConfirmAddCategory)
        advanceUntilIdle()

        assertThat(vm.uiState.value.customCategories).hasSize(1)
        val createdId = vm.uiState.value.customCategories.single().id

        catRepo.inUseCategoryIds = setOf(createdId)
        vm.onAction(SettingsAction.DeleteCustomCategory(createdId))
        advanceUntilIdle()
        assertThat(vm.uiState.value.error).isEqualTo(SettingsErrorType.CATEGORY_IN_USE)

        catRepo.inUseCategoryIds = emptySet()
        vm.onAction(SettingsAction.DeleteCustomCategory(createdId))
        advanceUntilIdle()
        assertThat(vm.uiState.value.customCategories).isEmpty()
    }
}
