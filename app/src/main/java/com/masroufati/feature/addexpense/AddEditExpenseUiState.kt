package com.masroufati.feature.addexpense

import androidx.compose.runtime.Immutable
import com.masroufati.core.model.Category

enum class AddExpenseFieldError {
    INVALID_AMOUNT,
    MISSING_CATEGORY,
    SAVE_FAILED,
}

@Immutable
data class AddEditExpenseUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val loadError: Boolean = false,
    val editingExpenseId: Long? = null,
    val amountInput: String = "",
    val selectedCategoryId: Long? = null,
    val noteInput: String = "",
    val dateEpochDay: Long = 0L,
    val categories: List<Category> = emptyList(),
    val currencyCode: String = "SAR",
    val isArabic: Boolean = true,
    val fieldError: AddExpenseFieldError? = null,
    val showDeleteDialog: Boolean = false,
) {
    val isEditMode: Boolean get() = editingExpenseId != null
}

sealed interface AddEditExpenseAction {
    data class UpdateAmount(val value: String) : AddEditExpenseAction
    data class SelectCategory(val categoryId: Long) : AddEditExpenseAction
    data class UpdateNote(val value: String) : AddEditExpenseAction
    data class UpdateDate(val epochDay: Long) : AddEditExpenseAction
    data object Save : AddEditExpenseAction
    data object RequestDelete : AddEditExpenseAction
    data object DismissDeleteDialog : AddEditExpenseAction
    data object ConfirmDelete : AddEditExpenseAction
    data object RetryLoad : AddEditExpenseAction
}

sealed interface AddEditExpenseEvent {
    data object Saved : AddEditExpenseEvent
    data object Deleted : AddEditExpenseEvent
}
