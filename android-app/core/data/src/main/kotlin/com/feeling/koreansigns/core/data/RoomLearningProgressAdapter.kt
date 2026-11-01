package com.feeling.koreansigns.core.data

import androidx.room.withTransaction
import com.feeling.koreansigns.core.data.db.CardProgressEntity
import com.feeling.koreansigns.core.data.db.FeelingDatabase
import com.feeling.koreansigns.core.data.db.ProgressDao
import com.feeling.koreansigns.core.data.db.RecentCardEntity
import com.feeling.koreansigns.core.data.db.SessionDao
import com.feeling.koreansigns.core.data.db.toDomain
import com.feeling.koreansigns.core.data.db.toEntity
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.CardProgress
import com.feeling.koreansigns.core.domain.ClockPort
import com.feeling.koreansigns.core.domain.LearningProgressPort
import com.feeling.koreansigns.core.domain.MasteryPolicy
import com.feeling.koreansigns.core.domain.PersistAnswerCommand
import com.feeling.koreansigns.core.domain.PersistAnswerResult
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.domain.StudyConflict
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomLearningProgressAdapter
    @Inject
    constructor(
        private val database: FeelingDatabase,
        private val progressDao: ProgressDao,
        private val sessionDao: SessionDao,
        private val clock: ClockPort,
    ) : LearningProgressPort {
        override fun observeProgress(): Flow<List<CardProgress>> =
            progressDao
                .observeAll()
                .map { rows ->
                    rows.map { it.toDomain() }
                }.distinctUntilChanged()

        override suspend fun recordAnswer(command: PersistAnswerCommand): PersistAnswerResult =
            database.withTransaction {
                val record = sessionDao.get(command.sessionId.value) ?: throw StudyConflict("Session not found")
                val session = record.toDomain()
                val answer = command.answer
                if (session.currentCard != answer.cardId ||
                    session.stage !in
                    setOf(
                        com.feeling.koreansigns.core.domain.SessionStage.QUESTION,
                        com.feeling.koreansigns.core.domain.SessionStage.REVEAL,
                    )
                ) {
                    throw StudyConflict("Inactive session or stale card command")
                }
                val existing = sessionDao.getAnswer(command.sessionId.value, answer.cardId.value)
                if (existing != null) {
                    val progress =
                        progressDao.get(answer.cardId.value)
                            ?: throw StudyConflict("Answer progress is missing")
                    return@withTransaction PersistAnswerResult(
                        session = session,
                        progress = progress.toDomain(),
                        inserted = false,
                    )
                }

                val updatedSession =
                    session.answer(
                        card = answer.cardId,
                        answer = answer.answer,
                        input = answer.input,
                        atMillis = answer.answeredAtMillis,
                    )
                sessionDao.upsert(updatedSession.toEntity())
                val persistedAnswer = updatedSession.answers.getValue(answer.cardId)
                sessionDao.upsertAnswer(
                    persistedAnswer.toEntity(command.sessionId, session.startedAtMillis),
                )

                val previous = progressDao.get(answer.cardId.value)
                val progress =
                    CardProgressEntity(
                        cardId = answer.cardId.value,
                        lastAnswer = answer.answer.name,
                        seenCount = (previous?.seenCount ?: 0) + 1,
                        mastered = previous?.mastered == true && answer.answer != RecallAnswer.NOT_YET,
                        favorite = previous?.favorite ?: false,
                        lastSeenAtMillis = persistedAnswer.answeredAtMillis,
                        favoritedAtMillis = previous?.favoritedAtMillis,
                    )
                progressDao.upsert(progress)
                progressDao.upsertRecent(
                    RecentCardEntity(
                        cardId = answer.cardId.value,
                        sequence = progressDao.maxRecentSequence() + 1,
                    ),
                )
                progressDao.trimRecent(RECENT_LIMIT)
                PersistAnswerResult(updatedSession, progress.toDomain(), inserted = true)
            }

        override suspend fun correctAnswer(command: PersistAnswerCommand): PersistAnswerResult =
            database.withTransaction {
                val session =
                    sessionDao.get(command.sessionId.value)?.toDomain()
                        ?: throw StudyConflict("Session not found")
                val answer = command.answer
                val corrected = session.changeAnswer(answer.cardId, answer.answer, answer.answeredAtMillis)
                val previous =
                    progressDao.get(answer.cardId.value)
                        ?: throw StudyConflict("Answer progress is missing")
                sessionDao.upsertAnswer(
                    corrected.answers.getValue(answer.cardId).toEntity(session.id, session.startedAtMillis),
                )
                val progress =
                    previous.copy(
                        lastAnswer = answer.answer.name,
                        mastered =
                            MasteryPolicy.isMastered(
                                answer.answer,
                                progressDao.completedKnownSessionCount(answer.cardId.value),
                            ),
                    )
                progressDao.upsert(progress)
                PersistAnswerResult(corrected, progress.toDomain(), inserted = false)
            }

        override suspend fun setFavorite(
            cardId: CardId,
            favorite: Boolean,
        ) {
            database.withTransaction {
                val previous = progressDao.get(cardId.value)
                progressDao.upsert(
                    CardProgressEntity(
                        cardId = cardId.value,
                        lastAnswer = previous?.lastAnswer,
                        seenCount = previous?.seenCount ?: 0,
                        mastered = previous?.mastered ?: false,
                        favorite = favorite,
                        lastSeenAtMillis = previous?.lastSeenAtMillis,
                        favoritedAtMillis = if (favorite) clock.nowMillis() else null,
                    ),
                )
            }
        }

        override suspend fun reset() {
            database.withTransaction {
                sessionDao.deleteAnswers()
                sessionDao.deleteSessions()
                progressDao.deleteRecent()
                progressDao.deleteProgress()
            }
        }

        private companion object {
            const val RECENT_LIMIT = 100
        }
    }
