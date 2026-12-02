package com.masroufati.feature.home

import androidx.compose.runtime.Immutable
import com.masroufati.core.model.Category
import com.masroufati.core.model.Expense
import java.time.YearMonth

@Immutable
data class DayExpenseGroup(
    val epochDay: Long,
    val totalMinorUnits: Long,
    val expenses: List<Expense>,
)

@Immutable
sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Error(
        val retryable: Boolean = true,
    ) : HomeUiState

    data class Content(
        val yearMonth: YearMonth,
        val monthlyTotalMinorUnits: Long,
        val monthlyTransactionCount: Int,
        val currencyCode: String,
        val isArabic: Boolean,
        val categories: List<Category>,
        val selectedCategoryId: Long?,
        val searchQuery: String,
        val dayGroups: List<DayExpenseGroup>,
        val hasActiveFilters: Boolean,
    ) : HomeUiState
}

sealed interface HomeAction {
    data class SelectCategory(val categoryId: Long?) : HomeAction
    data class UpdateSearchQuery(val query: String) : HomeAction
    data class ApplyExternalFilter(val yearMonth: YearMonth, val categoryId: Long?) : HomeAction
    data object ClearFilters : HomeAction
    data class DeleteExpense(val expense: Expense) : HomeAction
    data object UndoDelete : HomeAction
    data object Retry : HomeAction
}

sealed interface HomeEvent {
    data object ShowDeletedUndoSnackbar : HomeEvent
    data object ShowDeleteErrorSnackbar : HomeEvent
    data object ShowRestoreErrorSnackbar : HomeEvent
}
