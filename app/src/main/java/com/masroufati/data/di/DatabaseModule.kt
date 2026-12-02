package com.masroufati.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.masroufati.data.local.DatabaseSeederCallback
import com.masroufati.data.local.MasroufatiDatabase
import com.masroufati.data.local.dao.CategoryDao
import com.masroufati.data.local.dao.ExpenseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val PREFS_FILE_NAME = "masroufati_prefs"

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): MasroufatiDatabase =
        Room.databaseBuilder(
            context = context,
            klass = MasroufatiDatabase::class.java,
            name = MasroufatiDatabase.DB_NAME,
        )
            .addCallback(DatabaseSeederCallback())
            .build()

    @Provides
    fun provideExpenseDao(db: MasroufatiDatabase): ExpenseDao = db.expenseDao()

    @Provides
    fun provideCategoryDao(db: MasroufatiDatabase): CategoryDao = db.categoryDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile(PREFS_FILE_NAME) },
        )
}
