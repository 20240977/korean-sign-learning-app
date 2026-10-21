package com.feeling.koreansigns.core.data.di

import com.feeling.koreansigns.core.data.StaticAppConfigurationAdapter
import com.feeling.koreansigns.core.domain.AppConfigurationPort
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
    abstract fun bindAppConfigurationPort(adapter: StaticAppConfigurationAdapter): AppConfigurationPort
}
