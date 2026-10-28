package com.feeling.koreansigns.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query(
        "SELECT p.* FROM card_progress p LEFT JOIN recent_card r ON p.card_id = r.card_id " +
            "ORDER BY COALESCE(r.sequence, 0) DESC, p.card_id",
    )
    fun observeAll(): Flow<List<CardProgressEntity>>

    @Query("SELECT * FROM card_progress WHERE card_id = :cardId LIMIT 1")
    suspend fun get(cardId: String): CardProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: CardProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecent(recent: RecentCardEntity)

    @Query("SELECT COALESCE(MAX(sequence), 0) FROM recent_card")
    suspend fun maxRecentSequence(): Long

    @Query(
        "SELECT COUNT(DISTINCT session_answer.session_id) FROM session_answer " +
            "INNER JOIN study_session ON study_session.id = session_answer.session_id " +
            "WHERE session_answer.card_id = :cardId AND session_answer.answer = 'I_KNOW' " +
            "AND study_session.status = 'COMPLETED'",
    )
    suspend fun completedKnownSessionCount(cardId: String): Int

    @Query(
        "DELETE FROM recent_card WHERE card_id IN " +
            "(SELECT card_id FROM recent_card ORDER BY sequence DESC LIMIT -1 OFFSET :limit)",
    )
    suspend fun trimRecent(limit: Int)

    @Query("DELETE FROM recent_card")
    suspend fun deleteRecent()

    @Query("DELETE FROM card_progress")
    suspend fun deleteProgress()
}
