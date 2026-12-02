package com.masroufati.data.di

import com.masroufati.data.repository.CategoryRepository
import com.masroufati.data.repository.ExpenseRepository
import com.masroufati.data.repository.OfflineCategoryRepository
import com.masroufati.data.repository.OfflineExpenseRepository
import com.masroufati.data.repository.OfflinePreferencesRepository
import com.masroufati.data.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindExpenseRepository(
        impl: OfflineExpenseRepository,
    ): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: OfflineCategoryRepository,
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(
        impl: OfflinePreferencesRepository,
    ): PreferencesRepository
}
