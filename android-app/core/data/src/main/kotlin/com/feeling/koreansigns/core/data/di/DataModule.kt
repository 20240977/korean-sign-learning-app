package com.feeling.koreansigns.core.data.di

import com.feeling.koreansigns.core.data.OfflinePronunciationPlayer
import com.feeling.koreansigns.core.data.PreferencesUserSettingsAdapter
import com.feeling.koreansigns.core.data.RoomCardCatalogAdapter
import com.feeling.koreansigns.core.data.RoomLearningProgressAdapter
import com.feeling.koreansigns.core.data.RoomSessionAdapter
import com.feeling.koreansigns.core.data.StaticAppConfigurationAdapter
import com.feeling.koreansigns.core.data.SystemClockAdapter
import com.feeling.koreansigns.core.domain.AppConfigurationPort
import com.feeling.koreansigns.core.domain.CardCatalogPort
import com.feeling.koreansigns.core.domain.ClockPort
import com.feeling.koreansigns.core.domain.LearningProgressPort
import com.feeling.koreansigns.core.domain.PronunciationPlayerPort
import com.feeling.koreansigns.core.domain.SessionPort
import com.feeling.koreansigns.core.domain.UserSettingsPort
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindPronunciationPlayer(adapter: OfflinePronunciationPlayer): PronunciationPlayerPort

    @Binds
    @Singleton
    abstract fun bindAppConfigurationPort(adapter: StaticAppConfigurationAdapter): AppConfigurationPort

    @Binds
    @Singleton
    abstract fun bindCardCatalogPort(adapter: RoomCardCatalogAdapter): CardCatalogPort

    @Binds
    @Singleton
    abstract fun bindLearningProgressPort(adapter: RoomLearningProgressAdapter): LearningProgressPort

    @Binds
    @Singleton
    abstract fun bindSessionPort(adapter: RoomSessionAdapter): SessionPort

    @Binds
    @Singleton
    abstract fun bindUserSettingsPort(adapter: PreferencesUserSettingsAdapter): UserSettingsPort

    @Binds
    @Singleton
    abstract fun bindClockPort(adapter: SystemClockAdapter): ClockPort
}
