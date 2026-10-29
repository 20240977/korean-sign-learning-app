package com.feeling.koreansigns.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.feeling.koreansigns.core.domain.LearningProgressPort
import com.feeling.koreansigns.core.domain.UserSettingsPort
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** Durable intent closes the process-death gap between Room and DataStore resets. */
@Singleton
class LearningResetCoordinator
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
        private val progress: LearningProgressPort,
        private val settings: UserSettingsPort,
    ) {
        private val commands = Mutex()

        suspend fun reset() =
            commands.withLock {
                dataStore.edit { it[PENDING] = true }
                finish()
            }

        suspend fun recover(): Boolean =
            commands.withLock {
                val pending = dataStore.data.first()[PENDING] == true
                if (pending) finish()
                pending
            }

        private suspend fun finish() {
            progress.reset()
            settings.reset()
            dataStore.edit { it.remove(PENDING) }
        }

        private companion object {
            val PENDING = booleanPreferencesKey("learning_reset_pending")
        }
    }
