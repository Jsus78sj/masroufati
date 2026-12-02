package com.masroufati.core.model

import androidx.compose.runtime.Immutable

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class AppLanguage(val tag: String) {
    ARABIC("ar"),
    ENGLISH("en"),
}

@Immutable
data class UserPreferences(
    val currencyCode: String = DEFAULT_CURRENCY,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.ARABIC,
) {
    companion object {
        const val DEFAULT_CURRENCY = "SAR"
    }
}
