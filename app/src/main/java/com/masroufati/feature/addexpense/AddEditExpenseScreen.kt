package com.masroufati.feature.addexpense

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.masroufati.R
import com.masroufati.core.common.CurrencyFormatter
import com.masroufati.core.common.MonthDateHelper
import com.masroufati.core.designsystem.component.CategoryChip
import com.masroufati.core.designsystem.component.CategoryIconMapper
import com.masroufati.core.designsystem.component.ErrorStateView
import com.masroufati.core.designsystem.component.LoadingSkeletonList
import com.masroufati.core.designsystem.theme.MasroufatiTheme
import com.masroufati.core.designsystem.theme.MasroufatiThemeTokens
import com.masroufati.core.designsystem.theme.tabular
import com.masroufati.core.model.Category
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private val MaxFormWidth = 640.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditExpenseScreen(
    uiState: AddEditExpenseUiState,
    onAction: (AddEditExpenseAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { onAction(AddEditExpenseAction.DismissDeleteDialog) },
            title = { Text(text = stringResource(R.string.dialog_delete_expense_title)) },
            text = { Text(text = stringResource(R.string.dialog_delete_expense_body)) },
            confirmButton = {
                TextButton(onClick = { onAction(AddEditExpenseAction.ConfirmDelete) }) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(AddEditExpenseAction.DismissDeleteDialog) }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (showDatePicker) {
        val initialMillis = remember(uiState.dateEpochDay) {
            LocalDate.ofEpochDay(uiState.dateEpochDay)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selectedEpochDay = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
                            onAction(AddEditExpenseAction.UpdateDate(selectedEpochDay))
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(text = stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (uiState.isEditMode) R.string.edit_expense_title else R.string.add_expense_title,
                        ),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(spacing.touchTarget),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    if (uiState.isEditMode && !uiState.isLoading && !uiState.loadError) {
                        IconButton(
                            onClick = { onAction(AddEditExpenseAction.RequestDelete) },
                            modifier = Modifier.size(spacing.touchTarget),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_expense),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            if (!uiState.isLoading && !uiState.loadError) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = spacing.xs,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = spacing.lg, vertical = spacing.md),
                        contentAlignment = Alignment.Center,
                    ) {
                        Button(
                            onClick = { onAction(AddEditExpenseAction.Save) },
                            enabled = !uiState.isSaving,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = MaxFormWidth)
                                .defaultMinSize(minHeight = spacing.touchTarget),
                        ) {
                            Text(
                                text = stringResource(
                                    if (uiState.isEditMode) R.string.action_update_expense else R.string.action_save_expense,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when {
                uiState.isLoading -> {
                    LoadingSkeletonList(
                        modifier = Modifier.widthIn(max = MaxFormWidth),
                    )
                }

                uiState.loadError -> {
                    ErrorStateView(
                        title = stringResource(R.string.error_load_single_expense),
                        description = stringResource(R.string.error_load_expenses_desc),
                        onRetry = { onAction(AddEditExpenseAction.RetryLoad) },
                        modifier = Modifier.widthIn(max = MaxFormWidth),
                    )
                }

                else -> {
                    val currencyLabel = remember(uiState.currencyCode, uiState.isArabic) {
                        CurrencyFormatter.currencyDisplayLabel(uiState.currencyCode, uiState.isArabic)
                    }
                    val dateLabel = remember(uiState.dateEpochDay, uiState.isArabic) {
                        MonthDateHelper.formatShortDay(uiState.dateEpochDay, uiState.isArabic)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = MaxFormWidth)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = spacing.lg, vertical = spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.lg),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(spacing.lg),
                                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                            ) {
                                Text(
                                    text = stringResource(R.string.field_amount_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedTextField(
                                    value = uiState.amountInput,
                                    onValueChange = { onAction(AddEditExpenseAction.UpdateAmount(it)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    isError = uiState.fieldError == AddExpenseFieldError.INVALID_AMOUNT,
                                    textStyle = MaterialTheme.typography.displaySmall.tabular(),
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.field_amount_placeholder),
                                            style = MaterialTheme.typography.displaySmall.tabular(),
                                        )
                                    },
                                    suffix = {
                                        Text(
                                            text = currencyLabel,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Next,
                                    ),
                                    shape = MaterialTheme.shapes.small,
                                )
                                uiState.fieldError?.let { error ->
                                    val errorRes = when (error) {
                                        AddExpenseFieldError.INVALID_AMOUNT -> R.string.error_invalid_amount
                                        AddExpenseFieldError.MISSING_CATEGORY -> R.string.error_select_category
                                        AddExpenseFieldError.SAVE_FAILED -> R.string.error_save_expense
                                    }
                                    Text(
                                        text = stringResource(errorRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            Text(
                                text = stringResource(R.string.field_category_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                            ) {
                                uiState.categories.forEach { category ->
                                    CategoryChip(
                                        label = category.localizedName(uiState.isArabic),
                                        selected = uiState.selectedCategoryId == category.id,
                                        onClick = { onAction(AddEditExpenseAction.SelectCategory(category.id)) },
                                        leadingIcon = CategoryIconMapper.iconFor(category.iconKey),
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            Text(
                                text = stringResource(R.string.field_note_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                value = uiState.noteInput,
                                onValueChange = { onAction(AddEditExpenseAction.UpdateNote(it)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = MaterialTheme.shapes.small,
                                placeholder = {
                                    Text(text = stringResource(R.string.field_note_placeholder))
                                },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            Text(
                                text = stringResource(R.string.field_date_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                shape = CircleShape,
                                modifier = Modifier.defaultMinSize(minHeight = spacing.touchTarget),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                    )
                                    Text(
                                        text = if (uiState.dateEpochDay == MonthDateHelper.todayEpochDay()) {
                                            "${stringResource(R.string.home_day_today)} — $dateLabel"
                                        } else {
                                            dateLabel
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Add Expense Arabic RTL", locale = "ar", showBackground = true)
@Preview(name = "Add Expense Dark LTR", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AddEditExpenseScreenPreview() {
    MasroufatiTheme {
        AddEditExpenseScreen(
            uiState = AddEditExpenseUiState(
                isLoading = false,
                amountInput = "45.50",
                selectedCategoryId = 1L,
                noteInput = "غداء",
                dateEpochDay = MonthDateHelper.todayEpochDay(),
                categories = listOf(
                    Category(1L, "طعام", "Food", "food", "primary", true),
                    Category(2L, "مواصلات", "Transport", "transport", "primary", true),
                    Category(3L, "فواتير", "Bills", "bills", "tertiary", true),
                ),
            ),
            onAction = {},
            onNavigateBack = {},
        )
    }
}
