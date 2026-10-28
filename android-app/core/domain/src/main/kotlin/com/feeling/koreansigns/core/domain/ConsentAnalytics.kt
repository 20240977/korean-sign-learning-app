package com.feeling.koreansigns.core.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

object AnalyticsSchema {
    val properties =
        mapOf(
            "onboarding_viewed" to setOf("step", "locale"),
            "language_selected" to setOf("locale"),
            "interest_selected" to setOf("category_id", "selected"),
            "session_started" to setOf("source", "category_id", "set_size"),
            "card_presented" to setOf("card_id", "position", "session_id"),
            "card_answered" to setOf("card_id", "answer", "input_method", "response_ms"),
            "answer_changed" to setOf("card_id", "from", "to"),
            "pronunciation_played" to setOf("card_id", "provider", "trigger", "fallback_used"),
            "favorite_changed" to setOf("card_id", "selected"),
            "session_completed" to setOf("set_size", "known_count", "not_yet_count", "duration_ms"),
            "review_started" to setOf("filter", "card_count"),
            "settings_changed" to setOf("setting_name", "value"),
            "learning_data_reset" to emptySet(),
        )

    fun valid(event: AnalyticsEvent): Boolean {
        val keys = properties[event.name] ?: return false
        return event.properties.keys.all { it in keys } &&
            event.properties.values.all { it.matches(Regex("[A-Za-z0-9_.-]{1,64}")) }
    }
}

class ConsentAnalytics(
    private val settings: UserSettingsPort,
    private val sink: AnalyticsPort,
) {
    @Suppress("TooGenericExceptionCaught") // Optional third-party sinks must not fail a learning action.
    suspend fun track(event: AnalyticsEvent) {
        if (!AnalyticsSchema.valid(event)) return
        try {
            if (settings.settings.first().analyticsConsent) sink.track(event)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Optional analytics must never turn a committed learning action into an error.
        }
    }
}
