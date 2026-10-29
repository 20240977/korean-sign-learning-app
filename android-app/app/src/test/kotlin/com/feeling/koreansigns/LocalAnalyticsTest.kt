package com.feeling.koreansigns

import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.UserSettings
import com.feeling.koreansigns.core.domain.UserSettingsPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAnalyticsTest {
    @Test
    fun consentBoundsSchemaAndRevocationAreEnforced() =
        runBlocking {
            val settings = Settings()
            val scope = CoroutineScope(coroutineContext + SupervisorJob())
            try {
                val analytics = LocalAnalytics(settings, scope)
                analytics.track("session_started", "set_size" to "5")
                assertTrue(analytics.snapshot().isEmpty())
                settings.update { it.copy(analyticsConsent = true) }
                yield()
                repeat(105) { analytics.track("session_started", "set_size" to "5") }
                assertEquals(100, analytics.snapshot().size)
                analytics.track("unknown_event")
                analytics.track("card_answered", "email" to "private")
                assertEquals(100, analytics.snapshot().size)
                analytics.clear()
                val before = settings.settings.value
                analytics.settingsChanged(
                    before,
                    before.copy(locale = LocaleTag("ja"), interests = setOf(CategoryId.FOOD)),
                )
                assertEquals(
                    setOf("language_selected", "interest_selected", "settings_changed"),
                    analytics.snapshot().map { it.name }.toSet(),
                )
                settings.update { it.copy(analyticsConsent = false) }
                yield()
                assertTrue(analytics.snapshot().isEmpty())
            } finally {
                scope.cancel()
            }
        }

    private class Settings : UserSettingsPort {
        override val settings = MutableStateFlow(UserSettings())

        override suspend fun update(transform: (UserSettings) -> UserSettings) {
            settings.value = transform(settings.value)
        }

        override suspend fun reset() {
            settings.value = UserSettings()
        }
    }
}
