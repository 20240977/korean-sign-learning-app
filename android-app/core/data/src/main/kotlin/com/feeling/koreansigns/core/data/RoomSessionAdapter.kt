package com.feeling.koreansigns.core.data

import androidx.room.withTransaction
import com.feeling.koreansigns.core.data.db.FeelingDatabase
import com.feeling.koreansigns.core.data.db.ProgressDao
import com.feeling.koreansigns.core.data.db.SessionDao
import com.feeling.koreansigns.core.data.db.toDomain
import com.feeling.koreansigns.core.data.db.toEntity
import com.feeling.koreansigns.core.domain.MasteryPolicy
import com.feeling.koreansigns.core.domain.SessionId
import com.feeling.koreansigns.core.domain.SessionPort
import com.feeling.koreansigns.core.domain.SessionStage
import com.feeling.koreansigns.core.domain.StudyConflict
import com.feeling.koreansigns.core.domain.StudySession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomSessionAdapter
    @Inject
    constructor(
        private val database: FeelingDatabase,
        private val sessionDao: SessionDao,
        private val progressDao: ProgressDao,
    ) : SessionPort {
        override fun observeHistory(): Flow<List<StudySession>> =
            sessionDao.observeHistory().map { records -> records.map { it.toDomain() } }

        override suspend fun get(id: SessionId): StudySession? = sessionDao.get(id.value)?.toDomain()

        override fun observeActive(): Flow<StudySession?> =
            sessionDao.observeActive().map {
                it?.toDomain()
            }

        override suspend fun create(session: StudySession) {
            database.withTransaction {
                if (sessionDao.getActive() != null) throw StudyConflict("An active session already exists")
                sessionDao.insert(session.toEntity())
            }
        }

        override suspend fun update(session: StudySession) {
            database.withTransaction {
                val current =
                    sessionDao.get(session.id.value)?.toDomain()
                        ?: throw StudyConflict("Session not found")
                val sameDeck = current.cardIds == session.cardIds && current.startedAtMillis == session.startedAtMillis
                val sameAnswers = current.answers == session.answers
                val advances =
                    current.stage == SessionStage.REVEAL &&
                        session.stage == SessionStage.QUESTION &&
                        session.index == current.index + 1
                val abandons =
                    current.stage in setOf(SessionStage.QUESTION, SessionStage.REVEAL) &&
                        session.stage == SessionStage.ABANDONED &&
                        session.index == current.index
                val validTransition = advances || abandons
                if (!sameDeck || !sameAnswers || !validTransition) {
                    throw StudyConflict("Stale or unsupported session update")
                }
                sessionDao.upsert(session.toEntity())
            }
        }

        override suspend fun complete(
            id: SessionId,
            completedAtMillis: Long,
        ) {
            database.withTransaction {
                val session = sessionDao.get(id.value)?.toDomain() ?: throw StudyConflict("Session not found")
                val completed = session.next(completedAtMillis)
                if (completed.stage != SessionStage.COMPLETED) throw StudyConflict("Session is not complete")
                sessionDao.upsert(completed.toEntity())
                completed.answers.values.forEach { answer ->
                    val progress = progressDao.get(answer.cardId.value) ?: return@forEach
                    val knownSessions = progressDao.completedKnownSessionCount(answer.cardId.value)
                    progressDao.upsert(
                        progress.copy(
                            mastered =
                                MasteryPolicy.isMastered(
                                    lastAnswer =
                                        progress.lastAnswer?.let {
                                            com.feeling.koreansigns.core.domain.RecallAnswer
                                                .valueOf(it)
                                        },
                                    completedKnownSessionCount = knownSessions,
                                ),
                        ),
                    )
                }
            }
        }
    }
