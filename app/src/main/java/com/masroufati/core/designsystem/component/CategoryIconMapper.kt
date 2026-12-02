package com.masroufati.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector
import com.masroufati.R

object CategoryIconMapper {
    const val KEY_FOOD = "food"
    const val KEY_TRANSPORT = "transport"
    const val KEY_BILLS = "bills"
    const val KEY_SHOPPING = "shopping"
    const val KEY_HEALTH = "health"
    const val KEY_OTHER = "other"

    fun iconFor(iconKey: String): ImageVector =
        when (iconKey) {
            KEY_FOOD -> Icons.Outlined.Restaurant
            KEY_TRANSPORT -> Icons.Outlined.DirectionsBus
            KEY_BILLS -> Icons.Outlined.ReceiptLong
            KEY_SHOPPING -> Icons.Outlined.ShoppingBag
            KEY_HEALTH -> Icons.Outlined.LocalHospital
            else -> Icons.Outlined.Category
        }

    @StringRes
    fun labelResFor(iconKey: String): Int =
        when (iconKey) {
            KEY_FOOD -> R.string.category_food
            KEY_TRANSPORT -> R.string.category_transport
            KEY_BILLS -> R.string.category_bills
            KEY_SHOPPING -> R.string.category_shopping
            KEY_HEALTH -> R.string.category_health
            else -> R.string.category_other
        }
}
