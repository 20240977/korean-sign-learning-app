package com.feeling.koreansigns.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.feeling.koreansigns.core.data.db.ContentDao
import com.feeling.koreansigns.core.data.db.FeelingDatabase
import com.feeling.koreansigns.core.data.db.ProgressDao
import com.feeling.koreansigns.core.data.db.SessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): FeelingDatabase =
        Room
            .databaseBuilder(
                context,
                FeelingDatabase::class.java,
                "feeling.db",
            ).addMigrations(FeelingDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideContentDao(database: FeelingDatabase): ContentDao = database.contentDao()

    @Provides
    fun provideProgressDao(database: FeelingDatabase): ProgressDao = database.progressDao()

    @Provides
    fun provideSessionDao(database: FeelingDatabase): SessionDao = database.sessionDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            produceFile = { context.preferencesDataStoreFile("user_settings") },
        )
}
