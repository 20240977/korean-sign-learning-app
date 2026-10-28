package com.feeling.koreansigns.core.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ConsentAnalyticsTest {
    @Test
    fun `off blocks transmission and failure never rolls back learning`() =
        runBlocking {
            val settings = Settings()
            val recorded = mutableListOf<AnalyticsEvent>()
            val analytics = ConsentAnalytics(settings) { recorded += it }
            val event = AnalyticsEvent("session_started", mapOf("set_size" to "5"))
            analytics.track(event)
            assertEquals(0, recorded.size)
            settings.update { it.copy(analyticsConsent = true) }
            analytics.track(event)
            assertEquals(1, recorded.size)
            ConsentAnalytics(settings) { error("Network unavailable") }.track(event)
        }

    @Test
    fun `unknown properties and personal paths are rejected`() {
        assertFalse(AnalyticsSchema.valid(AnalyticsEvent("card_answered", mapOf("email" to "person"))))
        assertFalse(AnalyticsSchema.valid(AnalyticsEvent("settings_changed", mapOf("value" to "C:/private"))))
        assertEquals(13, AnalyticsSchema.properties.size)
    }

    private class Settings : UserSettingsPort {
        override val settings = MutableStateFlow(UserSettings())

        override suspend fun update(transform: (UserSettings) -> UserSettings) {
            settings.value =
                transform(settings.value)
        }

        override suspend fun reset() {
            settings.value = UserSettings()
        }
    }
}
