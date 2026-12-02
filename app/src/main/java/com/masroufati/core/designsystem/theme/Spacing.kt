package com.masroufati.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Strict 4/8dp grid tokens from docs/DESIGN.md.
 */
@Immutable
data class MasroufatiSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val touchTarget: Dp = 48.dp,
    val iconContainer: Dp = 40.dp,
    val stateIconContainer: Dp = 64.dp,
    val progressTrackHeight: Dp = 10.dp,
    val hairline: Dp = 1.dp,
)

val LocalMasroufatiSpacing = staticCompositionLocalOf { MasroufatiSpacing() }
