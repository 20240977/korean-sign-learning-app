package com.feeling.koreansigns.core.data

import com.feeling.koreansigns.core.domain.AppConfiguration
import com.feeling.koreansigns.core.domain.AppConfigurationPort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StaticAppConfigurationAdapter
    @Inject
    constructor() : AppConfigurationPort {
        override fun load(): AppConfiguration =
            AppConfiguration(
                displayName = "Feeling",
                contentVersion = "phase-1-foundation",
            )
    }
