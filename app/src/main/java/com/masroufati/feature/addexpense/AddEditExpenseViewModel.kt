package com.masroufati.feature.addexpense

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masroufati.core.common.CurrencyFormatter
import com.masroufati.core.common.MonthDateHelper
import com.masroufati.core.model.AppLanguage
import com.masroufati.core.model.DataResult
import com.masroufati.data.repository.CategoryRepository
import com.masroufati.data.repository.ExpenseRepository
import com.masroufati.data.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AddEditExpenseViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AddEditExpenseUiState(
            isLoading = true,
            editingExpenseId = savedStateHandle[KEY_EDIT_ID],
            amountInput = savedStateHandle[KEY_AMOUNT] ?: "",
            selectedCategoryId = savedStateHandle[KEY_CATEGORY_ID],
            noteInput = savedStateHandle[KEY_NOTE] ?: "",
            dateEpochDay = savedStateHandle[KEY_DATE_EPOCH_DAY] ?: MonthDateHelper.todayEpochDay(),
        ),
    )
    val uiState: StateFlow<AddEditExpenseUiState> = _uiState.asStateFlow()

    private val _events = Channel<AddEditExpenseEvent>(Channel.BUFFERED)
    val events: Flow<AddEditExpenseEvent> = _events.receiveAsFlow()

    private var initializedForExpenseId: Long? = UNINITIALIZED_SENTINEL

    init {
        viewModelScope.launch {
            combine(
                categoryRepository.observeCategories(),
                preferencesRepository.userPreferences,
            ) { categories, prefs ->
                categories to prefs
            }.collect { (categories, prefs) ->
                _uiState.update { current ->
                    val resolvedCategory = current.selectedCategoryId
                        ?.takeIf { id -> categories.any { it.id == id } }
                        ?: categories.firstOrNull()?.id
                    savedStateHandle[KEY_CATEGORY_ID] = resolvedCategory
                    current.copy(
                        categories = categories,
                        selectedCategoryId = resolvedCategory,
                        currencyCode = prefs.currencyCode,
                        isArabic = prefs.appLanguage == AppLanguage.ARABIC,
                        isLoading = if (current.editingExpenseId == null) false else current.isLoading,
                    )
                }
            }
        }
    }

    fun initialize(expenseId: Long?) {
        if (initializedForExpenseId == expenseId) return
        initializedForExpenseId = expenseId

        if (expenseId == null) {
            val preservedDraft = savedStateHandle.get<Long?>(KEY_EDIT_ID) == null &&
                !savedStateHandle.get<String>(KEY_AMOUNT).isNullOrEmpty()
            if (!preservedDraft) {
                val today = MonthDateHelper.todayEpochDay()
                savedStateHandle[KEY_EDIT_ID] = null
                savedStateHandle[KEY_AMOUNT] = ""
                savedStateHandle[KEY_NOTE] = ""
                savedStateHandle[KEY_DATE_EPOCH_DAY] = today
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = false,
                        editingExpenseId = null,
                        amountInput = "",
                        noteInput = "",
                        dateEpochDay = today,
                        fieldError = null,
                        showDeleteDialog = false,
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, loadError = false) }
            }
            return
        }

        loadExistingExpense(expenseId)
    }

    fun onAction(action: AddEditExpenseAction) {
        when (action) {
            is AddEditExpenseAction.UpdateAmount -> {
                savedStateHandle[KEY_AMOUNT] = action.value
                _uiState.update {
                    it.copy(amountInput = action.value, fieldError = null)
                }
            }

            is AddEditExpenseAction.SelectCategory -> {
                savedStateHandle[KEY_CATEGORY_ID] = action.categoryId
                _uiState.update {
                    it.copy(selectedCategoryId = action.categoryId, fieldError = null)
                }
            }

            is AddEditExpenseAction.UpdateNote -> {
                savedStateHandle[KEY_NOTE] = action.value
                _uiState.update { it.copy(noteInput = action.value) }
            }

            is AddEditExpenseAction.UpdateDate -> {
                savedStateHandle[KEY_DATE_EPOCH_DAY] = action.epochDay
                _uiState.update { it.copy(dateEpochDay = action.epochDay) }
            }

            AddEditExpenseAction.Save -> saveExpense()
            AddEditExpenseAction.RequestDelete -> _uiState.update { it.copy(showDeleteDialog = true) }
            AddEditExpenseAction.DismissDeleteDialog -> _uiState.update { it.copy(showDeleteDialog = false) }
            AddEditExpenseAction.ConfirmDelete -> deleteExpense()
            AddEditExpenseAction.RetryLoad -> {
                val id = _uiState.value.editingExpenseId
                if (id != null) loadExistingExpense(id)
            }
        }
    }

    private fun loadExistingExpense(expenseId: Long) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, loadError = false, editingExpenseId = expenseId)
            }
            when (val result = expenseRepository.getExpenseById(expenseId)) {
                is DataResult.Success -> {
                    val expense = result.data
                    val amountText = CurrencyFormatter.minorUnitsToInputString(expense.amountMinorUnits)
                    savedStateHandle[KEY_EDIT_ID] = expense.id
                    savedStateHandle[KEY_AMOUNT] = amountText
                    savedStateHandle[KEY_CATEGORY_ID] = expense.category.id
                    savedStateHandle[KEY_NOTE] = expense.note.orEmpty()
                    savedStateHandle[KEY_DATE_EPOCH_DAY] = expense.dateEpochDay
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = false,
                            editingExpenseId = expense.id,
                            amountInput = amountText,
                            selectedCategoryId = expense.category.id,
                            noteInput = expense.note.orEmpty(),
                            dateEpochDay = expense.dateEpochDay,
                            fieldError = null,
                        )
                    }
                }

                is DataResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, loadError = true) }
                }
            }
        }
    }

    private fun saveExpense() {
        val current = _uiState.value
        if (current.isSaving) return

        val minorUnits = CurrencyFormatter.parsePositiveMinorUnits(current.amountInput)
        if (minorUnits == null) {
            _uiState.update { it.copy(fieldError = AddExpenseFieldError.INVALID_AMOUNT) }
            return
        }
        val categoryId = current.selectedCategoryId
        if (categoryId == null) {
            _uiState.update { it.copy(fieldError = AddExpenseFieldError.MISSING_CATEGORY) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, fieldError = null) }
            val result = expenseRepository.saveExpense(
                id = current.editingExpenseId ?: 0L,
                amountMinorUnits = minorUnits,
                categoryId = categoryId,
                note = current.noteInput,
                dateEpochDay = current.dateEpochDay,
            )
            when (result) {
                is DataResult.Success -> {
                    clearDraft()
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(AddEditExpenseEvent.Saved)
                }

                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, fieldError = AddExpenseFieldError.SAVE_FAILED)
                    }
                }
            }
        }
    }

    private fun deleteExpense() {
        val id = _uiState.value.editingExpenseId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(showDeleteDialog = false, isSaving = true) }
            when (expenseRepository.deleteExpense(id)) {
                is DataResult.Success -> {
                    clearDraft()
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(AddEditExpenseEvent.Deleted)
                }

                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, fieldError = AddExpenseFieldError.SAVE_FAILED)
                    }
                }
            }
        }
    }

    private fun clearDraft() {
        savedStateHandle[KEY_EDIT_ID] = null
        savedStateHandle[KEY_AMOUNT] = ""
        savedStateHandle[KEY_NOTE] = ""
        initializedForExpenseId = UNINITIALIZED_SENTINEL
    }

    companion object {
        private const val UNINITIALIZED_SENTINEL = -999L
        private const val KEY_EDIT_ID = "draft_edit_id"
        private const val KEY_AMOUNT = "draft_amount"
        private const val KEY_CATEGORY_ID = "draft_category_id"
        private const val KEY_NOTE = "draft_note"
        private const val KEY_DATE_EPOCH_DAY = "draft_date_epoch_day"
    }
}
