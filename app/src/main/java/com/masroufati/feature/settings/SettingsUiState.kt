package com.masroufati.feature.settings

import androidx.compose.runtime.Immutable
import com.masroufati.core.designsystem.component.CategoryIconMapper
import com.masroufati.core.model.AppLanguage
import com.masroufati.core.model.Category
import com.masroufati.core.model.ThemeMode
import com.masroufati.core.model.UserPreferences

enum class SettingsErrorType {
    CATEGORY_NAME_EMPTY,
    CATEGORY_IN_USE,
    SAVE_FAILED,
}

@Immutable
data class SettingsUiState(
    val isLoading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val customCategories: List<Category> = emptyList(),
    val showAddCategoryDialog: Boolean = false,
    val newCategoryNameAr: String = "",
    val newCategoryNameEn: String = "",
    val newCategoryIconKey: String = CategoryIconMapper.KEY_OTHER,
    val error: SettingsErrorType? = null,
)

sealed interface SettingsAction {
    data class SelectCurrency(val code: String) : SettingsAction
    data class SelectLanguage(val language: AppLanguage) : SettingsAction
    data class SelectTheme(val themeMode: ThemeMode) : SettingsAction
    data object OpenAddCategoryDialog : SettingsAction
    data object DismissAddCategoryDialog : SettingsAction
    data class UpdateNewCategoryNameAr(val value: String) : SettingsAction
    data class UpdateNewCategoryNameEn(val value: String) : SettingsAction
    data class SelectNewCategoryIcon(val iconKey: String) : SettingsAction
    data object ConfirmAddCategory : SettingsAction
    data class DeleteCustomCategory(val categoryId: Long) : SettingsAction
    data object ClearError : SettingsAction
}

sealed interface SettingsEvent {
    data class ApplyAppLocale(val languageTag: String) : SettingsEvent
}
