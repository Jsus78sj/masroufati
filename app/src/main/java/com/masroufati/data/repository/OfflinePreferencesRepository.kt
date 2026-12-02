package com.masroufati.data.repository

import com.masroufati.core.model.AppLanguage
import com.masroufati.core.model.ThemeMode
import com.masroufati.core.model.UserPreferences
import com.masroufati.data.di.IoDispatcher
import com.masroufati.data.preferences.PreferencesDataSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

@Singleton
class OfflinePreferencesRepository @Inject constructor(
    private val dataSource: PreferencesDataSource,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PreferencesRepository {

    override val userPreferences: Flow<UserPreferences> =
        dataSource.userPreferences.flowOn(ioDispatcher)

    override suspend fun setCurrencyCode(code: String) = withContext(ioDispatcher) {
        dataSource.setCurrencyCode(code)
    }

    override suspend fun setThemeMode(mode: ThemeMode) = withContext(ioDispatcher) {
        dataSource.setThemeMode(mode)
    }

    override suspend fun setAppLanguage(language: AppLanguage) = withContext(ioDispatcher) {
        dataSource.setAppLanguage(language)
    }
}
