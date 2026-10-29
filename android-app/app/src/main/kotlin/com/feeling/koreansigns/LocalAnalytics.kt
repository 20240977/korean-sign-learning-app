package com.feeling.koreansigns

import com.feeling.koreansigns.core.domain.AnalyticsEvent
import com.feeling.koreansigns.core.domain.ConsentAnalytics
import com.feeling.koreansigns.core.domain.UserSettings
import com.feeling.koreansigns.core.domain.UserSettingsPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Development-only bounded memory diagnostics. No files, personal identifiers or network destination. */
class LocalAnalytics(
    settings: UserSettingsPort,
    scope: CoroutineScope,
) {
    private val events = ArrayDeque<AnalyticsEvent>()
    private val consent =
        ConsentAnalytics(settings) { event ->
            if (BuildConfig.DEBUG) {
                synchronized(events) {
                    if (events.size == LIMIT) events.removeFirst()
                    events.addLast(event)
                }
            }
        }

    init {
        scope.launch {
            settings.settings.collect { if (!it.analyticsConsent) clear() }
        }
    }

    suspend fun track(
        name: String,
        vararg fields: Pair<String, String>,
    ) {
        consent.track(AnalyticsEvent(name, fields.toMap()))
    }

    fun clear() = synchronized(events) { events.clear() }

    internal fun snapshot(): List<AnalyticsEvent> = synchronized(events) { events.toList() }

    suspend fun settingsChanged(
        before: UserSettings,
        after: UserSettings,
    ) {
        if (before.locale != after.locale) track("language_selected", "locale" to after.locale.value)
        (before.interests union after.interests).forEach { category ->
            if ((category in before.interests) != (category in after.interests)) {
                track(
                    "interest_selected",
                    "category_id" to category.name,
                    "selected" to (category in after.interests).toString(),
                )
            }
        }
        val fields =
            listOf(
                "locale" to (before.locale.value to after.locale.value),
                "session_size" to (before.sessionSize.value.toString() to after.sessionSize.value.toString()),
                "haptics" to (before.playback.hapticsEnabled.toString() to after.playback.hapticsEnabled.toString()),
                "autoplay" to (before.playback.autoplayEnabled.toString() to after.playback.autoplayEnabled.toString()),
                "voice" to (before.playback.voiceProvider.name to after.playback.voiceProvider.name),
                "analytics" to (before.analyticsConsent.toString() to after.analyticsConsent.toString()),
            )
        fields.filter { it.second.first != it.second.second }.forEach { (name, values) ->
            track("settings_changed", "setting_name" to name, "value" to values.second)
        }
    }

    private companion object {
        const val LIMIT = 100
    }
}
