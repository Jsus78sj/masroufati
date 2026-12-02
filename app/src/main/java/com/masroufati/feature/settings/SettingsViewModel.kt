package com.masroufati.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masroufati.core.designsystem.component.CategoryIconMapper
import com.masroufati.core.model.DataErrorReason
import com.masroufati.core.model.DataResult
import com.masroufati.data.repository.CategoryRepository
import com.masroufati.data.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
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
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(
                preferencesRepository.userPreferences,
                categoryRepository.observeCategories(),
            ) { prefs, categories ->
                prefs to categories.filterNot { it.isDefault }
            }.collect { (prefs, custom) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        preferences = prefs,
                        customCategories = custom,
                    )
                }
            }
        }
    }

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.SelectCurrency -> runPreferenceWrite {
                preferencesRepository.setCurrencyCode(action.code)
            }

            is SettingsAction.SelectLanguage -> runPreferenceWrite {
                preferencesRepository.setAppLanguage(action.language)
                _events.send(SettingsEvent.ApplyAppLocale(action.language.tag))
            }

            is SettingsAction.SelectTheme -> runPreferenceWrite {
                preferencesRepository.setThemeMode(action.themeMode)
            }

            SettingsAction.OpenAddCategoryDialog -> {
                _uiState.update {
                    it.copy(
                        showAddCategoryDialog = true,
                        newCategoryNameAr = "",
                        newCategoryNameEn = "",
                        newCategoryIconKey = CategoryIconMapper.KEY_OTHER,
                        error = null,
                    )
                }
            }

            SettingsAction.DismissAddCategoryDialog -> {
                _uiState.update { it.copy(showAddCategoryDialog = false, error = null) }
            }

            is SettingsAction.UpdateNewCategoryNameAr -> {
                _uiState.update { it.copy(newCategoryNameAr = action.value, error = null) }
            }

            is SettingsAction.UpdateNewCategoryNameEn -> {
                _uiState.update { it.copy(newCategoryNameEn = action.value) }
            }

            is SettingsAction.SelectNewCategoryIcon -> {
                _uiState.update { it.copy(newCategoryIconKey = action.iconKey) }
            }

            SettingsAction.ConfirmAddCategory -> addCustomCategory()
            is SettingsAction.DeleteCustomCategory -> deleteCustomCategory(action.categoryId)
            SettingsAction.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun runPreferenceWrite(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
                _uiState.update { it.copy(error = null) }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                _uiState.update { it.copy(error = SettingsErrorType.SAVE_FAILED) }
            }
        }
    }

    private fun addCustomCategory() {
        val current = _uiState.value
        val nameAr = current.newCategoryNameAr.trim()
        if (nameAr.isEmpty()) {
            _uiState.update { it.copy(error = SettingsErrorType.CATEGORY_NAME_EMPTY) }
            return
        }
        viewModelScope.launch {
            when (
                categoryRepository.addCustomCategory(
                    nameAr = nameAr,
                    nameEn = current.newCategoryNameEn.trim().ifEmpty { nameAr },
                    iconKey = current.newCategoryIconKey,
                )
            ) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            showAddCategoryDialog = false,
                            newCategoryNameAr = "",
                            newCategoryNameEn = "",
                            error = null,
                        )
                    }
                }

                is DataResult.Error -> {
                    _uiState.update { it.copy(error = SettingsErrorType.SAVE_FAILED) }
                }
            }
        }
    }

    private fun deleteCustomCategory(categoryId: Long) {
        viewModelScope.launch {
            when (val result = categoryRepository.deleteCustomCategory(categoryId)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(error = null) }
                }

                is DataResult.Error -> {
                    val mapped = if (result.reason == DataErrorReason.INVALID_INPUT) {
                        SettingsErrorType.CATEGORY_IN_USE
                    } else {
                        SettingsErrorType.SAVE_FAILED
                    }
                    _uiState.update { it.copy(error = mapped) }
                }
            }
        }
    }
}
