package com.feeling.koreansigns.core.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Application operations depend only on domain ports, never UI or persistence types. */
class LearningService(
    private val catalog: CardCatalogPort,
    private val sessions: SessionPort,
    private val progress: LearningProgressPort,
    private val clock: ClockPort,
    private val ids: IdGeneratorPort,
) {
    private val commands = Mutex()

    suspend fun start(
        command: StartSessionCommand,
        reviewIds: Set<CardId>? = null,
    ): StudySession =
        commands.withLock {
            val cards =
                catalog
                    .observePublishedCards()
                    .first()
                    .map { it.content }
                    .filter { reviewIds == null || it.id in reviewIds }
            val selected =
                SessionSelectionPolicy.select(
                    cards,
                    command.requestedSize,
                    command.category,
                    command.interests,
                    command.firstSession,
                )
            val active = sessions.observeActive().first()
            if (active != null) throw StudyConflict("Finish or leave the active session first")
            val session = StudySession.start(ids.newSessionId(), selected, clock.nowMillis())
            sessions.create(session)
            session
        }

    suspend fun answer(command: AnswerCardCommand): PersistAnswerResult =
        commands.withLock {
            progress.recordAnswer(
                PersistAnswerCommand(
                    command.sessionId,
                    SessionAnswer(command.cardId, command.answer, command.input, command.answeredAtMillis),
                ),
            )
        }

    suspend fun correct(command: ChangeAnswerCommand): PersistAnswerResult =
        commands.withLock {
            progress.correctAnswer(
                PersistAnswerCommand(
                    command.sessionId,
                    SessionAnswer(command.cardId, command.answer, AnswerInput.BUTTON, command.changedAtMillis),
                ),
            )
        }

    suspend fun advance(id: SessionId): StudySession =
        commands.withLock {
            val current = sessions.get(id) ?: throw StudyConflict("Session not found")
            val next = current.next(clock.nowMillis())
            if (next.stage == SessionStage.COMPLETED) {
                sessions.complete(id, requireNotNull(next.endedAtMillis))
            } else {
                sessions.update(next)
            }
            requireNotNull(sessions.get(id))
        }

    suspend fun leave(id: SessionId): StudySession =
        commands.withLock {
            val current = sessions.get(id) ?: throw StudyConflict("Session not found")
            val abandoned = current.abandon(clock.nowMillis())
            if (current.stage in setOf(SessionStage.QUESTION, SessionStage.REVEAL)) sessions.update(abandoned)
            abandoned
        }

    fun review(filter: ReviewFilter): Flow<List<ReviewCard>> =
        combine(catalog.observePublishedCards(), progress.observeProgress()) { cards, records ->
            val byId = cards.associateBy { it.content.id }
            records
                .filter {
                    when (filter) {
                        ReviewFilter.NOT_YET -> it.lastAnswer == RecallAnswer.NOT_YET
                        ReviewFilter.FAVORITES -> it.favorite
                        ReviewFilter.RECENT -> it.seenCount > 0
                    }
                }.mapNotNull { record -> byId[record.cardId]?.let { ReviewCard(it, record) } }
        }
}
