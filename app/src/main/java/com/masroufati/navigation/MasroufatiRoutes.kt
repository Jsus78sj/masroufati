package com.masroufati.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.masroufati.R
import kotlinx.serialization.Serializable

@Serializable
sealed interface MasroufatiRoute : NavKey {
    @Serializable
    data object Home : MasroufatiRoute

    @Serializable
    data object MonthlySummary : MasroufatiRoute

    @Serializable
    data object Settings : MasroufatiRoute

    @Serializable
    data class AddEditExpense(val expenseId: Long? = null) : MasroufatiRoute
}

enum class TopLevelDestination(
    val route: MasroufatiRoute,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    HOME(
        route = MasroufatiRoute.Home,
        labelRes = R.string.nav_home,
        icon = Icons.Outlined.Home,
    ),
    SUMMARY(
        route = MasroufatiRoute.MonthlySummary,
        labelRes = R.string.nav_summary,
        icon = Icons.Outlined.BarChart,
    ),
    SETTINGS(
        route = MasroufatiRoute.Settings,
        labelRes = R.string.nav_settings,
        icon = Icons.Outlined.Settings,
    ),
}
