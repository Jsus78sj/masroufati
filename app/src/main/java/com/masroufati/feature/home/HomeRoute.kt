package com.masroufati.feature.home

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.masroufati.R

@Composable
fun HomeRoute(
    pendingFilter: PendingHomeFilter?,
    onConsumePendingFilter: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onExpenseClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val currentOnConsumePendingFilter by rememberUpdatedState(onConsumePendingFilter)

    LaunchedEffect(pendingFilter) {
        if (pendingFilter != null) {
            viewModel.onAction(
                HomeAction.ApplyExternalFilter(
                    yearMonth = pendingFilter.yearMonth,
                    categoryId = pendingFilter.categoryId,
                ),
            )
            currentOnConsumePendingFilter()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                HomeEvent.ShowDeletedUndoSnackbar -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_expense_deleted),
                        actionLabel = context.getString(R.string.action_undo),
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onAction(HomeAction.UndoDelete)
                    }
                }

                HomeEvent.ShowDeleteErrorSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_delete_failed),
                        duration = SnackbarDuration.Short,
                    )
                }

                HomeEvent.ShowRestoreErrorSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_restore_failed),
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    HomeScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onAddExpenseClick = onAddExpenseClick,
        onExpenseClick = onExpenseClick,
        modifier = modifier,
    )
}
