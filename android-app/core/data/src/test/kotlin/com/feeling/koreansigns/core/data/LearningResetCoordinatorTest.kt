package com.feeling.koreansigns.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.CardProgress
import com.feeling.koreansigns.core.domain.LearningProgressPort
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.PersistAnswerCommand
import com.feeling.koreansigns.core.domain.PersistAnswerResult
import com.feeling.koreansigns.core.domain.UserSettingsPort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningResetCoordinatorTest {
    @Test
    fun interruptedResetIsResumedBeforeUse() =
        runBlocking {
            val store = MemoryStore()
            val settings = PreferencesUserSettingsAdapter(store)
            settings.update { it.copy(locale = LocaleTag("ja"), analyticsConsent = true) }
            val progress = Progress()
            val failingSettings =
                object : UserSettingsPort by settings {
                    override suspend fun reset() {
                        error("simulated interruption after Room commit")
                    }
                }
            assertTrue(runCatching { LearningResetCoordinator(store, progress, failingSettings).reset() }.isFailure)
            assertEquals(1, progress.resets)
            assertEquals(
                "ja",
                settings.settings
                    .first()
                    .locale.value,
            )
            val recreated = LearningResetCoordinator(store, progress, settings)
            assertTrue(recreated.recover())
            assertEquals(2, progress.resets)
            assertEquals(
                "en",
                settings.settings
                    .first()
                    .locale.value,
            )
            assertFalse(settings.settings.first().analyticsConsent)
            assertFalse(recreated.recover())
            assertEquals(2, progress.resets)
        }

    @Test
    fun failedRoomResetKeepsIntentAndDoesNotClearSettings() =
        runBlocking {
            val store = MemoryStore()
            val settings = PreferencesUserSettingsAdapter(store)
            settings.update { it.copy(locale = LocaleTag("ja")) }
            val progress = Progress(fail = true)
            val coordinator = LearningResetCoordinator(store, progress, settings)
            assertTrue(runCatching { coordinator.reset() }.isFailure)
            assertEquals(
                "ja",
                settings.settings
                    .first()
                    .locale.value,
            )
            progress.fail = false
            assertTrue(coordinator.recover())
            assertEquals(
                "en",
                settings.settings
                    .first()
                    .locale.value,
            )
        }

    private class MemoryStore : DataStore<Preferences> {
        override val data = MutableStateFlow<Preferences>(emptyPreferences())

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            data.value = transform(data.value)
            return data.value
        }
    }

    private class Progress(
        var fail: Boolean = false,
    ) : LearningProgressPort {
        var resets = 0

        override fun observeProgress() = MutableStateFlow(emptyList<CardProgress>())

        override suspend fun recordAnswer(command: PersistAnswerCommand): PersistAnswerResult = error("unused")

        override suspend fun correctAnswer(command: PersistAnswerCommand): PersistAnswerResult = error("unused")

        override suspend fun setFavorite(
            cardId: CardId,
            favorite: Boolean,
        ) = Unit

        override suspend fun reset() {
            if (fail) error("simulated disk failure")
            resets++
        }
    }
}
