package com.masroufati.feature.summary

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.masroufati.R
import com.masroufati.core.common.CurrencyFormatter
import com.masroufati.core.common.MonthDateHelper
import com.masroufati.core.designsystem.component.CategoryIconMapper
import com.masroufati.core.designsystem.component.EmptyStateView
import com.masroufati.core.designsystem.component.ErrorStateView
import com.masroufati.core.designsystem.component.LoadingSkeletonList
import com.masroufati.core.designsystem.component.rememberReduceMotionPreference
import com.masroufati.core.designsystem.theme.MasroufatiTheme
import com.masroufati.core.designsystem.theme.MasroufatiThemeTokens
import com.masroufati.core.designsystem.theme.tabular
import com.masroufati.core.model.Category
import com.masroufati.core.model.CategorySummary
import java.time.YearMonth

private val MaxSummaryWidth = 720.dp
private const val BAR_ANIMATION_MS = 220
private const val PREVIEW_YEAR = 2026

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlySummaryScreen(
    uiState: MonthlySummaryUiState,
    onAction: (MonthlySummaryAction) -> Unit,
    onCategoryClick: (YearMonth, Long) -> Unit,
    onAddExpenseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.summary_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (uiState) {
                MonthlySummaryUiState.Loading -> {
                    LoadingSkeletonList(modifier = Modifier.widthIn(max = MaxSummaryWidth))
                }

                is MonthlySummaryUiState.Error -> {
                    ErrorStateView(
                        title = stringResource(R.string.error_load_expenses_title),
                        description = stringResource(R.string.error_load_expenses_desc),
                        onRetry = { onAction(MonthlySummaryAction.Retry) },
                        modifier = Modifier.widthIn(max = MaxSummaryWidth),
                    )
                }

                is MonthlySummaryUiState.Content -> {
                    SummaryContentList(
                        state = uiState,
                        onAction = onAction,
                        onCategoryClick = onCategoryClick,
                        onAddExpenseClick = onAddExpenseClick,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = MaxSummaryWidth),
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryContentList(
    state: MonthlySummaryUiState.Content,
    onAction: (MonthlySummaryAction) -> Unit,
    onCategoryClick: (YearMonth, Long) -> Unit,
    onAddExpenseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    val monthLabel = remember(state.yearMonth, state.isArabic) {
        MonthDateHelper.formatMonthLabel(state.yearMonth, state.isArabic)
    }
    val formattedTotal = remember(state.totalMinorUnits) {
        CurrencyFormatter.formatNumber(state.totalMinorUnits)
    }
    val currencyLabel = remember(state.currencyCode, state.isArabic) {
        CurrencyFormatter.currencyDisplayLabel(state.currencyCode, state.isArabic)
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.sm,
            bottom = spacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        item(key = "month_stepper", contentType = "stepper") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.xs, vertical = spacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { onAction(MonthlySummaryAction.PreviousMonth) },
                        modifier = Modifier.size(spacing.touchTarget),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.cd_previous_month),
                        )
                    }

                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    IconButton(
                        onClick = { onAction(MonthlySummaryAction.NextMonth) },
                        enabled = state.canStepNext,
                        modifier = Modifier.size(spacing.touchTarget),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.cd_next_month),
                        )
                    }
                }
            }
        }

        item(key = "total_hero", contentType = "hero") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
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
                        Text(
                            text = pluralStringResource(
                                id = R.plurals.transaction_count,
                                count = state.transactionCount,
                                state.transactionCount,
                            ),
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        Text(
                            text = formattedTotal,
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
                }
            }
        }

        if (state.breakdown.isEmpty()) {
            item(key = "empty_month", contentType = "empty") {
                EmptyStateView(
                    title = stringResource(R.string.summary_empty_title),
                    description = stringResource(R.string.summary_empty_desc),
                    actionLabel = stringResource(R.string.action_add_first_expense),
                    onActionClick = onAddExpenseClick,
                )
            }
        } else {
            item(key = "breakdown_header", contentType = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.xs)
                        .semantics { heading() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = stringResource(R.string.summary_by_category),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.summary_tap_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            itemsIndexed(
                items = state.breakdown,
                key = { _, item -> item.category.id },
                contentType = { _, _ -> "category_bar" },
            ) { index, item ->
                CategoryBreakdownCard(
                    summary = item,
                    isTopCategory = index == 0,
                    currencyCode = state.currencyCode,
                    isArabic = state.isArabic,
                    onClick = { onCategoryClick(state.yearMonth, item.category.id) },
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    summary: CategorySummary,
    isTopCategory: Boolean,
    currencyCode: String,
    isArabic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MasroufatiThemeTokens.spacing
    val categoryName = summary.category.localizedName(isArabic)
    val formattedAmount = remember(summary.totalMinorUnits, currencyCode, isArabic) {
        CurrencyFormatter.formatWithCurrency(summary.totalMinorUnits, currencyCode, isArabic)
    }
    val progressTarget = (summary.percentage / 100f).coerceIn(0f, 1f)
    val reduceMotion = rememberReduceMotionPreference()
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else BAR_ANIMATION_MS),
        label = "category_bar_progress",
    )
    val a11yDescription = stringResource(
        R.string.summary_category_a11y,
        categoryName,
        formattedAmount,
        summary.percentage,
    )

    val barColor = if (isTopCategory) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }
    val iconContainerColor = if (isTopCategory) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val iconTint = if (isTopCategory) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = a11yDescription
            },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    Box(
                        modifier = Modifier
                            .size(spacing.iconContainer)
                            .clip(MaterialTheme.shapes.small)
                            .background(iconContainerColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = CategoryIconMapper.iconFor(summary.category.iconKey),
                            contentDescription = null,
                            tint = iconTint,
                        )
                    }
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = formattedAmount,
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.summary_percent_format, summary.percentage),
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spacing.progressTrackHeight)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = animatedProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(barColor),
                )
            }
        }
    }
}

@Preview(name = "Summary Arabic RTL", locale = "ar", showBackground = true)
@Preview(name = "Summary Dark LTR", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MonthlySummaryScreenPreview() {
    val bills = Category(3L, "فواتير", "Bills", "bills", "tertiary", true)
    val food = Category(1L, "طعام", "Food", "food", "primary", true)
    MasroufatiTheme {
        MonthlySummaryScreen(
            uiState = MonthlySummaryUiState.Content(
                yearMonth = YearMonth.of(PREVIEW_YEAR, 12),
                canStepNext = false,
                totalMinorUnits = 20000L,
                transactionCount = 4,
                currencyCode = "SAR",
                isArabic = true,
                breakdown = listOf(
                    CategorySummary(category = bills, totalMinorUnits = 12000L, transactionCount = 1, percentage = 60),
                    CategorySummary(category = food, totalMinorUnits = 8000L, transactionCount = 3, percentage = 40),
                ),
            ),
            onAction = {},
            onCategoryClick = { _, _ -> },
            onAddExpenseClick = {},
        )
    }
}
