package com.masroufati.feature.summary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.YearMonth

@Composable
fun MonthlySummaryRoute(
    onCategoryClick: (YearMonth, Long) -> Unit,
    onAddExpenseClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MonthlySummaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MonthlySummaryScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onCategoryClick = onCategoryClick,
        onAddExpenseClick = onAddExpenseClick,
        modifier = modifier,
    )
}
