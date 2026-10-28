package com.feeling.koreansigns.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.PlaybackPreferences
import com.feeling.koreansigns.core.domain.SessionSize
import com.feeling.koreansigns.core.domain.UserSettings
import com.feeling.koreansigns.core.domain.UserSettingsPort
import com.feeling.koreansigns.core.domain.VoiceProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesUserSettingsAdapter
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) : UserSettingsPort {
        override val settings: Flow<UserSettings> =
            dataStore.data
                .catch { error ->
                    if (error is IOException) emit(emptyPreferences()) else throw error
                }.map(::toDomain)

        override suspend fun update(transform: (UserSettings) -> UserSettings) {
            dataStore.edit { preferences ->
                write(preferences, transform(toDomain(preferences)))
            }
        }

        override suspend fun reset() {
            dataStore.edit { preferences ->
                preferences.remove(Keys.LOCALE)
                preferences.remove(Keys.INTERESTS)
                preferences.remove(Keys.SESSION_SIZE)
                preferences.remove(Keys.HAPTICS)
                preferences.remove(Keys.AUTOPLAY)
                preferences.remove(Keys.VOICE_PROVIDER)
                preferences.remove(Keys.ANALYTICS)
            }
        }

        private fun toDomain(preferences: Preferences): UserSettings {
            val rawLocale = preferences[Keys.LOCALE] ?: DEFAULT_LOCALE
            val locale = runCatching { LocaleTag(rawLocale) }.getOrDefault(LocaleTag(DEFAULT_LOCALE))
            val interests =
                preferences[Keys.INTERESTS]
                    .orEmpty()
                    .mapNotNull { value -> runCatching { enumValueOf<CategoryId>(value) }.getOrNull() }
                    .toSet()
            val sessionSize =
                runCatching {
                    SessionSize(preferences[Keys.SESSION_SIZE] ?: SessionSize.SHORT.value)
                }.getOrDefault(SessionSize.SHORT)
            val voice =
                runCatching {
                    val rawVoice = preferences[Keys.VOICE_PROVIDER] ?: VoiceProvider.TYPECAST.name
                    enumValueOf<VoiceProvider>(rawVoice)
                }.getOrDefault(VoiceProvider.TYPECAST)
            return UserSettings(
                locale = locale,
                interests = interests,
                sessionSize = sessionSize,
                playback =
                    PlaybackPreferences(
                        hapticsEnabled = preferences[Keys.HAPTICS] ?: true,
                        autoplayEnabled = preferences[Keys.AUTOPLAY] ?: false,
                        voiceProvider = voice,
                    ),
                analyticsConsent = preferences[Keys.ANALYTICS] ?: false,
            )
        }

        private fun write(
            preferences: androidx.datastore.preferences.core.MutablePreferences,
            settings: UserSettings,
        ) {
            preferences[Keys.LOCALE] = settings.locale.value
            preferences[Keys.INTERESTS] = settings.interests.map { it.name }.toSet()
            preferences[Keys.SESSION_SIZE] = settings.sessionSize.value
            preferences[Keys.HAPTICS] = settings.playback.hapticsEnabled
            preferences[Keys.AUTOPLAY] = settings.playback.autoplayEnabled
            preferences[Keys.VOICE_PROVIDER] = settings.playback.voiceProvider.name
            preferences[Keys.ANALYTICS] = settings.analyticsConsent
        }

        private object Keys {
            val LOCALE = stringPreferencesKey("locale_tag")
            val INTERESTS = stringSetPreferencesKey("interest_ids")
            val SESSION_SIZE = intPreferencesKey("set_size")
            val HAPTICS = booleanPreferencesKey("haptic_enabled")
            val AUTOPLAY = booleanPreferencesKey("autoplay_enabled")
            val VOICE_PROVIDER = stringPreferencesKey("voice_provider")
            val ANALYTICS = booleanPreferencesKey("analytics_enabled")
        }

        private companion object {
            const val DEFAULT_LOCALE = "en"
        }
    }
