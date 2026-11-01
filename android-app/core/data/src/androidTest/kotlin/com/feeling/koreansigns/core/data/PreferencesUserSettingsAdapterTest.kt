package com.feeling.koreansigns.core.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.SessionSize
import com.feeling.koreansigns.core.domain.VoiceProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class PreferencesUserSettingsAdapterTest {
    @Test
    fun unknownVoiceProviderFallsBackToTypecast() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val file = File(context.cacheDir, "unknown-provider-${System.nanoTime()}.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
            dataStore.edit { it[stringPreferencesKey("voice_provider")] = "UNKNOWN" }
            assertEquals(
                VoiceProvider.TYPECAST,
                PreferencesUserSettingsAdapter(dataStore)
                    .settings
                    .first()
                    .playback.voiceProvider,
            )
        }

    @Test
    fun corruptedPreferencesAreReplacedAndRemainWritable() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val file = context.preferencesDataStoreFile("user_settings")
            file.parentFile?.mkdirs()
            file.writeBytes(byteArrayOf(-1, -1, -1, -1))
            val store =
                com.feeling.koreansigns.core.data.di.StorageModule
                    .providePreferencesDataStore(context)
            val adapter = PreferencesUserSettingsAdapter(store)
            assertEquals(
                "en",
                adapter.settings
                    .first()
                    .locale.value,
            )
            adapter.update { it.copy(locale = LocaleTag("ja")) }
            assertEquals(
                "ja",
                adapter.settings
                    .first()
                    .locale.value,
            )
        }

    @Test
    fun settingsRoundTripAndResetUseSafeDefaults() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val file = File(context.cacheDir, "settings-${System.nanoTime()}.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
            val adapter = PreferencesUserSettingsAdapter(dataStore)
            val seedVersion = ContentSeedVersionStore(dataStore)
            seedVersion.set(3L)

            adapter.update { settings ->
                settings.copy(
                    locale = LocaleTag("ja-JP"),
                    interests = setOf(CategoryId.FOOD),
                    sessionSize = SessionSize.EXTENDED,
                    playback = settings.playback.copy(voiceProvider = VoiceProvider.GEMINI),
                    analyticsConsent = true,
                )
            }
            val updated = adapter.settings.first()
            assertEquals("ja-JP", updated.locale.value)
            assertEquals(SessionSize.EXTENDED, updated.sessionSize)
            assertEquals(VoiceProvider.GEMINI, updated.playback.voiceProvider)

            adapter.reset()
            val reset = adapter.settings.first()
            assertEquals(LocaleTag("en"), reset.locale)
            assertEquals(SessionSize.SHORT, reset.sessionSize)
            assertEquals(3L, seedVersion.version.first())
            assertFalse(reset.playback.autoplayEnabled)
            assertFalse(reset.analyticsConsent)
        }
}
