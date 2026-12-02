package com.masroufati.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.masroufati.feature.addexpense.AddEditExpenseRoute
import com.masroufati.feature.home.HomeRoute
import com.masroufati.feature.home.PendingHomeFilter
import com.masroufati.feature.settings.SettingsRoute
import com.masroufati.feature.summary.MonthlySummaryRoute

@Composable
fun MasroufatiAppShell(
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(MasroufatiRoute.Home)
    var pendingHomeFilter by remember { mutableStateOf<PendingHomeFilter?>(null) }

    val currentRoute: NavKey = backStack.lastOrNull() ?: MasroufatiRoute.Home
    val isTopLevel = currentRoute is MasroufatiRoute.Home ||
        currentRoute is MasroufatiRoute.MonthlySummary ||
        currentRoute is MasroufatiRoute.Settings

    fun navigateSingleTop(destination: MasroufatiRoute) {
        if (currentRoute == destination) return
        if (destination == MasroufatiRoute.Home) {
            while (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
            if (backStack.firstOrNull() != MasroufatiRoute.Home) {
                backStack.clear()
                backStack.add(MasroufatiRoute.Home)
            }
        } else {
            while (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
            backStack.add(destination)
        }
    }

    val navContent: @Composable () -> Unit = {
        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            entryProvider = entryProvider {
                entry<MasroufatiRoute.Home> {
                    HomeRoute(
                        pendingFilter = pendingHomeFilter,
                        onPendingFilterConsumed = { pendingHomeFilter = null },
                        onAddExpenseClick = {
                            backStack.add(MasroufatiRoute.AddEditExpense(expenseId = null))
                        },
                        onExpenseClick = { expenseId ->
                            backStack.add(MasroufatiRoute.AddEditExpense(expenseId = expenseId))
                        },
                    )
                }

                entry<MasroufatiRoute.MonthlySummary> {
                    MonthlySummaryRoute(
                        onCategoryClick = { yearMonth, categoryId ->
                            pendingHomeFilter = PendingHomeFilter(
                                yearMonth = yearMonth,
                                categoryId = categoryId,
                            )
                            navigateSingleTop(MasroufatiRoute.Home)
                        },
                        onAddExpenseClick = {
                            backStack.add(MasroufatiRoute.AddEditExpense(expenseId = null))
                        },
                    )
                }

                entry<MasroufatiRoute.Settings> {
                    SettingsRoute()
                }

                entry<MasroufatiRoute.AddEditExpense> { route ->
                    AddEditExpenseRoute(
                        expenseId = route.expenseId,
                        onNavigateBack = {
                            if (backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                        },
                    )
                }
            },
        )
    }

    if (isTopLevel) {
        NavigationSuiteScaffold(
            modifier = modifier.fillMaxSize(),
            navigationSuiteColors = NavigationSuiteDefaults.colors(
                navigationBarContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                navigationRailContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            navigationSuiteItems = {
                TopLevelDestination.entries.forEach { dest ->
                    val selected = currentRoute == dest.route
                    item(
                        selected = selected,
                        onClick = { navigateSingleTop(dest.route) },
                        icon = {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = stringResource(dest.labelRes),
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(dest.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                    )
                }
            },
        ) {
            navContent()
        }
    } else {
        navContent()
    }
}
