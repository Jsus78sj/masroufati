package com.masroufati.data.repository

import com.masroufati.core.model.AppLanguage
import com.masroufati.core.model.ThemeMode
import com.masroufati.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val userPreferences: Flow<UserPreferences>
    suspend fun setCurrencyCode(code: String)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setAppLanguage(language: AppLanguage)
}
