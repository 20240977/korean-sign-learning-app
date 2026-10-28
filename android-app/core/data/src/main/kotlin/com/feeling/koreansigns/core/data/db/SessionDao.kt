package com.feeling.koreansigns.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Transaction
    @Query("SELECT * FROM study_session ORDER BY started_at DESC, id")
    fun observeHistory(): Flow<List<SessionRecord>>

    @Transaction
    @Query("SELECT * FROM study_session WHERE status IN ('QUESTION', 'REVEAL') ORDER BY started_at DESC LIMIT 1")
    fun observeActive(): Flow<SessionRecord?>

    @Transaction
    @Query("SELECT * FROM study_session WHERE status IN ('QUESTION', 'REVEAL') ORDER BY started_at DESC LIMIT 1")
    suspend fun getActive(): SessionRecord?

    @Transaction
    @Query("SELECT * FROM study_session WHERE id = :id LIMIT 1")
    suspend fun get(id: String): SessionRecord?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(session: StudySessionEntity)

    @Upsert
    suspend fun upsert(session: StudySessionEntity)

    @Query("SELECT * FROM session_answer WHERE session_id = :sessionId AND card_id = :cardId LIMIT 1")
    suspend fun getAnswer(
        sessionId: String,
        cardId: String,
    ): SessionAnswerEntity?

    @Upsert
    suspend fun upsertAnswer(answer: SessionAnswerEntity)

    @Query("DELETE FROM session_answer")
    suspend fun deleteAnswers()

    @Query("DELETE FROM study_session")
    suspend fun deleteSessions()
}
