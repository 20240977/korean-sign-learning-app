package com.feeling.koreansigns.core.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {
    @Transaction
    @Query("SELECT * FROM content_card WHERE published = 1 ORDER BY sort_order, id")
    fun observePublished(): Flow<List<CardRecord>>

    @Transaction
    @Query("SELECT * FROM content_card WHERE id = :id LIMIT 1")
    suspend fun get(id: String): CardRecord?

    @Upsert
    suspend fun upsertCards(cards: List<ContentCardEntity>)

    @Upsert
    suspend fun upsertTranslations(translations: List<CardTranslationEntity>)

    @Upsert
    suspend fun upsertAudioAssets(audioAssets: List<AudioAssetEntity>)

    @Query("DELETE FROM content_card")
    suspend fun deleteAll()
}
