package com.masroufati.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Design-system spacing tokens exposed through the theme. This is the app's single, intentional
 * CompositionLocal for spacing; it is read via `MasroufatiThemeTokens.spacing`.
 */
@Suppress("CompositionLocalAllowlist")
val LocalMasroufatiSpacing = staticCompositionLocalOf { MasroufatiSpacing() }
