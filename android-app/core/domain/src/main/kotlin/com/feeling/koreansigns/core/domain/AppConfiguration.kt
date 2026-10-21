package com.feeling.koreansigns.core.domain

data class AppConfiguration(
    val displayName: String,
    val contentVersion: String,
) {
    init {
        require(displayName.isNotBlank()) { "Display name must not be blank." }
        require(contentVersion.isNotBlank()) { "Content version must not be blank." }
    }
}

fun interface AppConfigurationPort {
    fun load(): AppConfiguration
}
