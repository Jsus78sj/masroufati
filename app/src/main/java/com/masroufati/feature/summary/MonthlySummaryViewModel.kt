package com.masroufati.feature.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masroufati.core.common.MonthDateHelper
import com.masroufati.core.model.AppLanguage
import com.masroufati.data.repository.ExpenseRepository
import com.masroufati.data.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MonthlySummaryViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val currentMonth = MonthDateHelper.currentYearMonth()
    private val selectedMonth = MutableStateFlow(currentMonth)
    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<MonthlySummaryUiState> = combine(
        selectedMonth,
        retryTrigger,
    ) { month, _ -> month }
        .flatMapLatest { month ->
            combine(
                expenseRepository.observeMonthlyOverview(month),
                preferencesRepository.userPreferences,
            ) { overview, prefs ->
                MonthlySummaryUiState.Content(
                    yearMonth = month,
                    canStepNext = month.isBefore(currentMonth),
                    totalMinorUnits = overview.totalMinorUnits,
                    transactionCount = overview.transactionCount,
                    currencyCode = prefs.currencyCode,
                    isArabic = prefs.appLanguage == AppLanguage.ARABIC,
                    breakdown = overview.categoryBreakdown,
                ) as MonthlySummaryUiState
            }.catch {
                emit(MonthlySummaryUiState.Error())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = MonthlySummaryUiState.Loading,
        )

    fun onAction(action: MonthlySummaryAction) {
        when (action) {
            MonthlySummaryAction.PreviousMonth -> {
                selectedMonth.value = selectedMonth.value.minusMonths(1)
            }

            MonthlySummaryAction.NextMonth -> {
                val next = selectedMonth.value.plusMonths(1)
                if (!next.isAfter(currentMonth)) {
                    selectedMonth.value = next
                }
            }

            MonthlySummaryAction.Retry -> {
                retryTrigger.value += 1
            }
        }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L
    }
}
