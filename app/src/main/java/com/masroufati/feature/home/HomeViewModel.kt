package com.masroufati.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masroufati.core.common.MonthDateHelper
import com.masroufati.core.model.AppLanguage
import com.masroufati.core.model.DataResult
import com.masroufati.core.model.Expense
import com.masroufati.data.repository.CategoryRepository
import com.masroufati.data.repository.ExpenseRepository
import com.masroufati.data.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)
    private val selectedMonth = MutableStateFlow(loadInitialYearMonth())
    private val selectedCategoryId = MutableStateFlow<Long?>(savedStateHandle[KEY_CATEGORY_ID])
    private val searchQuery = MutableStateFlow(savedStateHandle[KEY_SEARCH_QUERY] ?: "")

    private var lastDeletedExpense: Expense? = null

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    private val filterParams = combine(
        selectedMonth,
        selectedCategoryId,
        searchQuery,
        retryTrigger,
    ) { month, categoryId, query, _ ->
        FilterParams(month = month, categoryId = categoryId, query = query)
    }

    val uiState: StateFlow<HomeUiState> = filterParams
        .flatMapLatest { params ->
            combine(
                expenseRepository.observeExpenses(
                    yearMonth = params.month,
                    categoryId = params.categoryId,
                    query = params.query,
                ),
                expenseRepository.observeMonthlyOverview(params.month),
                categoryRepository.observeCategories(),
                preferencesRepository.userPreferences,
            ) { expenses, overview, categories, prefs ->
                val dayGroups = expenses
                    .groupBy { it.dateEpochDay }
                    .entries
                    .sortedByDescending { it.key }
                    .map { (epochDay, dayItems) ->
                        DayExpenseGroup(
                            epochDay = epochDay,
                            totalMinorUnits = dayItems.sumOf { it.amountMinorUnits },
                            expenses = dayItems,
                        )
                    }

                HomeUiState.Content(
                    yearMonth = params.month,
                    monthlyTotalMinorUnits = overview.totalMinorUnits,
                    monthlyTransactionCount = overview.transactionCount,
                    currencyCode = prefs.currencyCode,
                    isArabic = prefs.appLanguage == AppLanguage.ARABIC,
                    categories = categories,
                    selectedCategoryId = params.categoryId,
                    searchQuery = params.query,
                    dayGroups = dayGroups,
                    hasActiveFilters = params.categoryId != null || params.query.isNotBlank(),
                ) as HomeUiState
            }.catch {
                emit(HomeUiState.Error())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = HomeUiState.Loading,
        )

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.SelectCategory -> {
                selectedCategoryId.value = action.categoryId
                savedStateHandle[KEY_CATEGORY_ID] = action.categoryId
            }

            is HomeAction.UpdateSearchQuery -> {
                searchQuery.value = action.query
                savedStateHandle[KEY_SEARCH_QUERY] = action.query
            }

            is HomeAction.ApplyExternalFilter -> {
                selectedMonth.value = action.yearMonth
                selectedCategoryId.value = action.categoryId
                savedStateHandle[KEY_YEAR] = action.yearMonth.year
                savedStateHandle[KEY_MONTH] = action.yearMonth.monthValue
                savedStateHandle[KEY_CATEGORY_ID] = action.categoryId
            }

            HomeAction.ClearFilters -> {
                selectedCategoryId.value = null
                searchQuery.value = ""
                savedStateHandle[KEY_CATEGORY_ID] = null
                savedStateHandle[KEY_SEARCH_QUERY] = ""
            }

            is HomeAction.DeleteExpense -> deleteExpense(action.expense)
            HomeAction.UndoDelete -> undoDelete()
            HomeAction.Retry -> retryTrigger.value += 1
        }
    }

    private fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            when (expenseRepository.deleteExpense(expense.id)) {
                is DataResult.Success -> {
                    lastDeletedExpense = expense
                    _events.send(HomeEvent.ShowDeletedUndoSnackbar)
                }

                is DataResult.Error -> {
                    _events.send(HomeEvent.ShowDeleteErrorSnackbar)
                }
            }
        }
    }

    private fun undoDelete() {
        val toRestore = lastDeletedExpense ?: return
        lastDeletedExpense = null
        viewModelScope.launch {
            val result = expenseRepository.saveExpense(
                id = 0L,
                amountMinorUnits = toRestore.amountMinorUnits,
                categoryId = toRestore.category.id,
                note = toRestore.note,
                dateEpochDay = toRestore.dateEpochDay,
                createdAtMillis = toRestore.createdAtMillis,
            )
            if (result is DataResult.Error) {
                _events.send(HomeEvent.ShowRestoreErrorSnackbar)
            }
        }
    }

    private fun loadInitialYearMonth(): YearMonth {
        val year = savedStateHandle.get<Int>(KEY_YEAR)
        val month = savedStateHandle.get<Int>(KEY_MONTH)
        return if (year != null && month != null && month in 1..12) {
            YearMonth.of(year, month)
        } else {
            MonthDateHelper.currentYearMonth()
        }
    }

    private data class FilterParams(
        val month: YearMonth,
        val categoryId: Long?,
        val query: String,
    )

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L
        private const val KEY_CATEGORY_ID = "home_category_id"
        private const val KEY_SEARCH_QUERY = "home_search_query"
        private const val KEY_YEAR = "home_year"
        private const val KEY_MONTH = "home_month"
    }
}
