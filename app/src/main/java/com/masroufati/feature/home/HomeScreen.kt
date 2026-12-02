package com.masroufati.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.masroufati.R
import com.masroufati.core.common.CurrencyFormatter
import com.masroufati.core.common.MonthDateHelper
import com.masroufati.core.designsystem.component.CategoryChip
import com.masroufati.core.designsystem.component.CategoryIconMapper
import com.masroufati.core.designsystem.component.EmptyStateView
import com.masroufati.core.designsystem.component.ErrorStateView
import com.masroufati.core.designsystem.component.LoadingSkeletonList
import com.masroufati.core.designsystem.theme.MasroufatiTheme
import com.masroufati.core.designsystem.theme.MasroufatiThemeTokens
import com.masroufati.core.designsystem.theme.tabular
import com.masroufati.core.model.Category
import com.masroufati.core.model.Expense
import java.time.YearMonth

private val MaxContentWidth = 720.dp
private val FabBottomClearance = 88.dp
private const val PREVIEW_YEAR = 2026

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (HomeAction) -> Unit,
    onAddExpenseClick: () -> Unit,
    onExpenseClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    var isSearchOpen by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (isSearchOpen) {
                                onAction(HomeAction.UpdateSearchQuery(""))
                            }
                            isSearchOpen = !isSearchOpen
                        },
                        modifier = Modifier.size(spacing.touchTarget),
                    ) {
                        Icon(
                            imageVector = if (isSearchOpen) Icons.Outlined.Close else Icons.Outlined.Search,
                            contentDescription = stringResource(
                                if (isSearchOpen) R.string.cd_clear_search else R.string.cd_search,
                            ),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        floatingActionButton = {
            if (uiState is HomeUiState.Content) {
                ExtendedFloatingActionButton(
                    onClick = onAddExpenseClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = MaterialTheme.shapes.medium,
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.home_fab_add),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (uiState) {
                HomeUiState.Loading -> {
                    LoadingSkeletonList(
                        modifier = Modifier.widthIn(max = MaxContentWidth),
                    )
                }

                is HomeUiState.Error -> {
                    ErrorStateView(
                        title = stringResource(R.string.error_load_expenses_title),
                        description = stringResource(R.string.error_load_expenses_desc),
                        onRetry = { onAction(HomeAction.Retry) },
                        modifier = Modifier.widthIn(max = MaxContentWidth),
                    )
                }

                is HomeUiState.Content -> {
                    HomeContentList(
                        state = uiState,
                        isSearchOpen = isSearchOpen || uiState.searchQuery.isNotEmpty(),
                        onAction = onAction,
                        onAddExpenseClick = onAddExpenseClick,
                        onExpenseClick = onExpenseClick,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = MaxContentWidth),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeContentList(
    state: HomeUiState.Content,
    isSearchOpen: Boolean,
    onAction: (HomeAction) -> Unit,
    onAddExpenseClick: () -> Unit,
    onExpenseClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    val todayEpochDay = remember { MonthDateHelper.todayEpochDay() }
    val monthLabel = remember(state.yearMonth, state.isArabic) {
        MonthDateHelper.formatMonthLabel(state.yearMonth, state.isArabic)
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.sm,
            bottom = FabBottomClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        if (isSearchOpen) {
            item(key = "search_bar", contentType = "search") {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { onAction(HomeAction.UpdateSearchQuery(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    placeholder = {
                        Text(text = stringResource(R.string.home_search_placeholder))
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onAction(HomeAction.UpdateSearchQuery("")) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                )
                            }
                        }
                    },
                )
            }
        }

        item(key = "hero_summary", contentType = "hero") {
            MonthlyHeroSurface(
                monthLabel = monthLabel,
                totalMinorUnits = state.monthlyTotalMinorUnits,
                transactionCount = state.monthlyTransactionCount,
                currencyCode = state.currencyCode,
                isArabic = state.isArabic,
            )
        }

        item(key = "category_filters", contentType = "filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                item(key = "cat_all", contentType = "chip") {
                    CategoryChip(
                        label = stringResource(R.string.category_all),
                        selected = state.selectedCategoryId == null,
                        onClick = { onAction(HomeAction.SelectCategory(null)) },
                    )
                }
                items(
                    items = state.categories,
                    key = { it.id },
                    contentType = { "chip" },
                ) { category ->
                    CategoryChip(
                        label = category.localizedName(state.isArabic),
                        selected = state.selectedCategoryId == category.id,
                        onClick = { onAction(HomeAction.SelectCategory(category.id)) },
                    )
                }
            }
        }

        if (state.dayGroups.isEmpty()) {
            item(key = "empty_state", contentType = "empty") {
                if (state.hasActiveFilters) {
                    EmptyStateView(
                        title = stringResource(R.string.empty_filtered_title),
                        description = stringResource(R.string.empty_filtered_desc),
                        actionLabel = stringResource(R.string.action_clear_filters),
                        onActionClick = { onAction(HomeAction.ClearFilters) },
                    )
                } else {
                    EmptyStateView(
                        title = stringResource(R.string.empty_expenses_title),
                        description = stringResource(R.string.empty_expenses_desc),
                        actionLabel = stringResource(R.string.action_add_first_expense),
                        onActionClick = onAddExpenseClick,
                    )
                }
            }
        } else {
            items(
                items = state.dayGroups,
                key = { "day_${it.epochDay}" },
                contentType = { "day_group" },
            ) { group ->
                DayExpenseGroupSection(
                    group = group,
                    todayEpochDay = todayEpochDay,
                    currencyCode = state.currencyCode,
                    isArabic = state.isArabic,
                    onExpenseClick = onExpenseClick,
                    onDeleteClick = { onAction(HomeAction.DeleteExpense(it)) },
                )
            }
        }
    }
}

@Composable
private fun MonthlyHeroSurface(
    monthLabel: String,
    totalMinorUnits: Long,
    transactionCount: Int,
    currencyCode: String,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    val formattedNumber = remember(totalMinorUnits) {
        CurrencyFormatter.formatNumber(totalMinorUnits)
    }
    val currencyLabel = remember(currencyCode, isArabic) {
        CurrencyFormatter.currencyDisplayLabel(currencyCode, isArabic)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.offline_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(
                            horizontal = spacing.sm,
                            vertical = spacing.xs,
                        ),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Text(
                    text = formattedNumber,
                    style = MaterialTheme.typography.displaySmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = currencyLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = spacing.xs),
                )
            }

            Text(
                text = pluralStringResource(
                    id = R.plurals.transaction_count,
                    count = transactionCount,
                    transactionCount,
                ),
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DayExpenseGroupSection(
    group: DayExpenseGroup,
    todayEpochDay: Long,
    currencyCode: String,
    isArabic: Boolean,
    onExpenseClick: (Long) -> Unit,
    onDeleteClick: (Expense) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    val dayLabel = when (group.epochDay) {
        todayEpochDay -> stringResource(R.string.home_day_today)
        todayEpochDay - 1L -> stringResource(R.string.home_day_yesterday)
        else -> remember(group.epochDay, isArabic) {
            MonthDateHelper.formatShortDay(group.epochDay, isArabic)
        }
    }
    val dayTotal = remember(group.totalMinorUnits, currencyCode, isArabic) {
        CurrencyFormatter.formatWithCurrency(group.totalMinorUnits, currencyCode, isArabic)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.xs)
                .semantics { heading() },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = dayLabel,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = dayTotal,
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                group.expenses.forEachIndexed { index, expense ->
                    ExpenseRowItem(
                        expense = expense,
                        currencyCode = currencyCode,
                        isArabic = isArabic,
                        onClick = { onExpenseClick(expense.id) },
                        onDeleteClick = { onDeleteClick(expense) },
                    )
                    if (index < group.expenses.lastIndex) {
                        HorizontalDivider(
                            thickness = spacing.hairline,
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseRowItem(
    expense: Expense,
    currencyCode: String,
    isArabic: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    val isTertiaryAccent = expense.category.colorTokenKey == "tertiary"
    val iconBg = if (isTertiaryAccent) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val iconTint = if (isTertiaryAccent) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    val formattedAmount = remember(expense.amountMinorUnits, currencyCode, isArabic) {
        CurrencyFormatter.formatWithCurrency(expense.amountMinorUnits, currencyCode, isArabic)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = spacing.touchTarget)
            .clickable(onClick = onClick)
            .padding(
                start = spacing.lg,
                end = spacing.sm,
                top = spacing.md,
                bottom = spacing.md,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(spacing.iconContainer)
                .clip(MaterialTheme.shapes.small)
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = CategoryIconMapper.iconFor(expense.category.iconKey),
                contentDescription = null,
                tint = iconTint,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = expense.category.localizedName(isArabic),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!expense.note.isNullOrBlank()) {
                Text(
                    text = expense.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Text(
            text = formattedAmount,
            style = MaterialTheme.typography.titleMedium.tabular(),
            color = MaterialTheme.colorScheme.onSurface,
        )

        IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.size(spacing.touchTarget),
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_expense),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Home Arabic RTL", locale = "ar", showBackground = true)
@Preview(name = "Home Dark LTR", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun HomeScreenPreview() {
    val food = Category(1L, "طعام", "Food", "food", "primary", true)
    val bills = Category(3L, "فواتير", "Bills", "bills", "tertiary", true)
    val today = MonthDateHelper.todayEpochDay()
    MasroufatiTheme {
        HomeScreen(
            uiState = HomeUiState.Content(
                yearMonth = YearMonth.of(PREVIEW_YEAR, 12),
                monthlyTotalMinorUnits = 16550L,
                monthlyTransactionCount = 2,
                currencyCode = "SAR",
                isArabic = true,
                categories = listOf(food, bills),
                selectedCategoryId = null,
                searchQuery = "",
                dayGroups = listOf(
                    DayExpenseGroup(
                        epochDay = today,
                        totalMinorUnits = 16550L,
                        expenses = listOf(
                            Expense(
                                id = 1L,
                                amountMinorUnits = 4550L,
                                category = food,
                                note = "غداء",
                                dateEpochDay = today,
                                createdAtMillis = 1L,
                            ),
                            Expense(
                                id = 2L,
                                amountMinorUnits = 12000L,
                                category = bills,
                                note = "إنترنت",
                                dateEpochDay = today,
                                createdAtMillis = 2L,
                            ),
                        ),
                    ),
                ),
                hasActiveFilters = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onAddExpenseClick = {},
            onExpenseClick = {},
        )
    }
}
