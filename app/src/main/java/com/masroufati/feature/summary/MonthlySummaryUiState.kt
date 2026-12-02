package com.masroufati.feature.summary

import androidx.compose.runtime.Immutable
import com.masroufati.core.model.CategorySummary
import java.time.YearMonth

@Immutable
sealed interface MonthlySummaryUiState {
    data object Loading : MonthlySummaryUiState

    data class Error(
        val retryable: Boolean = true,
    ) : MonthlySummaryUiState

    data class Content(
        val yearMonth: YearMonth,
        val canStepNext: Boolean,
        val totalMinorUnits: Long,
        val transactionCount: Int,
        val currencyCode: String,
        val isArabic: Boolean,
        val breakdown: List<CategorySummary>,
    ) : MonthlySummaryUiState
}

sealed interface MonthlySummaryAction {
    data object PreviousMonth : MonthlySummaryAction
    data object NextMonth : MonthlySummaryAction
    data object Retry : MonthlySummaryAction
}
