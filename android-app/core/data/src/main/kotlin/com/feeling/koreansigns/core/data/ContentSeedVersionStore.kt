package com.feeling.koreansigns.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContentSeedVersionStore
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) {
        val version: Flow<Long> = dataStore.data.map { preferences -> preferences[KEY] ?: 0L }

        suspend fun set(version: Long) {
            require(version >= 0)
            dataStore.edit { preferences -> preferences[KEY] = version }
        }

        private companion object {
            val KEY = longPreferencesKey("content_seed_version")
        }
    }
