package com.feeling.koreansigns.core.domain

import java.util.Collections

enum class SessionStage { QUESTION, REVEAL, COMPLETED, ABANDONED }

data class SessionAnswer(
    val cardId: CardId,
    val answer: RecallAnswer,
    val input: AnswerInput,
    val answeredAtMillis: Long,
)

data class SessionPosition(
    val index: Int,
    val stage: SessionStage,
)

data class SessionTiming(
    val startedAtMillis: Long,
    val endedAtMillis: Long?,
)

data class StudySessionSnapshot(
    val id: SessionId,
    val cardIds: List<CardId>,
    val position: SessionPosition,
    val answers: Map<CardId, SessionAnswer>,
    val timing: SessionTiming,
)

/** No public copy/constructor: invalid restored or mutated aggregates cannot bypass transitions. */
class StudySession private constructor(
    private val snapshot: StudySessionSnapshot,
) {
    val id: SessionId get() = snapshot.id
    val cardIds: List<CardId> get() = snapshot.cardIds
    val index: Int get() = snapshot.position.index
    val stage: SessionStage get() = snapshot.position.stage
    val answers: Map<CardId, SessionAnswer> get() = snapshot.answers
    val startedAtMillis: Long get() = snapshot.timing.startedAtMillis
    val endedAtMillis: Long? get() = snapshot.timing.endedAtMillis
    val currentCard: CardId get() = cardIds[index]

    fun answer(
        card: CardId,
        answer: RecallAnswer,
        input: AnswerInput,
        atMillis: Long,
    ): StudySession {
        requireActiveCard(card)
        if (stage == SessionStage.REVEAL) return this
        val recordedAnswer =
            SessionAnswer(
                cardId = card,
                answer = answer,
                input = input,
                answeredAtMillis = timestamp(atMillis),
            )
        return transition(
            nextStage = SessionStage.REVEAL,
            updated = answers + (card to recordedAnswer),
        )
    }

    fun changeAnswer(
        card: CardId,
        answer: RecallAnswer,
        atMillis: Long,
    ): StudySession {
        requireActiveCard(card)
        if (stage != SessionStage.REVEAL) throw StudyConflict("Only revealed answers can be corrected")
        return transition(
            updated =
                answers +
                    (
                        card to
                            answers.getValue(card).copy(
                                answer = answer,
                                answeredAtMillis = timestamp(atMillis),
                            )
                    ),
        )
    }

    fun next(atMillis: Long): StudySession {
        if (stage == SessionStage.COMPLETED) return this
        if (stage != SessionStage.REVEAL) throw StudyConflict("Reveal the answer before advancing")
        return if (index == cardIds.lastIndex) {
            transition(SessionStage.COMPLETED, endedAt = timestamp(atMillis))
        } else {
            transition(SessionStage.QUESTION, nextIndex = index + 1)
        }
    }

    fun abandon(atMillis: Long): StudySession =
        if (stage == SessionStage.COMPLETED ||
            stage == SessionStage.ABANDONED
        ) {
            this
        } else {
            transition(SessionStage.ABANDONED, endedAt = timestamp(atMillis))
        }

    private fun requireActiveCard(card: CardId) {
        if (stage !in setOf(SessionStage.QUESTION, SessionStage.REVEAL) || card != currentCard) {
            throw StudyConflict("Inactive session or stale card command")
        }
    }

    // Wall-clock changes must not produce negative durations or reorder corrections before prior answers.
    private fun timestamp(value: Long): Long =
        maxOf(
            value,
            startedAtMillis,
            answers.values.maxOfOrNull { it.answeredAtMillis } ?: startedAtMillis,
        )

    private fun transition(
        nextStage: SessionStage = stage,
        nextIndex: Int = index,
        updated: Map<CardId, SessionAnswer> = answers,
        endedAt: Long? = endedAtMillis,
    ): StudySession =
        StudySession(
            snapshot.copy(
                position = SessionPosition(nextIndex, nextStage),
                answers = Collections.unmodifiableMap(updated.toMap()),
                timing = snapshot.timing.copy(endedAtMillis = endedAt),
            ),
        )

    companion object {
        private const val MAX_CARDS = 20

        fun start(
            id: SessionId,
            cards: List<CardId>,
            atMillis: Long,
        ): StudySession {
            require(cards.isNotEmpty() && cards.size <= MAX_CARDS && cards.distinct().size == cards.size)
            require(atMillis >= 0)
            return StudySession(
                StudySessionSnapshot(
                    id = id,
                    cardIds = Collections.unmodifiableList(cards.toList()),
                    position = SessionPosition(0, SessionStage.QUESTION),
                    answers = emptyMap(),
                    timing = SessionTiming(atMillis, null),
                ),
            )
        }

        fun restore(snapshot: StudySessionSnapshot): StudySession {
            validate(snapshot)
            return StudySession(
                snapshot.copy(
                    cardIds = Collections.unmodifiableList(snapshot.cardIds.toList()),
                    answers = Collections.unmodifiableMap(snapshot.answers.toMap()),
                ),
            )
        }

        private fun validate(snapshot: StudySessionSnapshot) {
            require(
                snapshot.cardIds.isNotEmpty() &&
                    snapshot.cardIds.size <= MAX_CARDS &&
                    snapshot.cardIds.distinct().size == snapshot.cardIds.size,
            )
            require(snapshot.position.index in snapshot.cardIds.indices)
            require(snapshot.answers.keys.all { it in snapshot.cardIds })
            require(snapshot.cardIds.take(snapshot.position.index).all { it in snapshot.answers })
            require(snapshot.cardIds.drop(snapshot.position.index + 1).none { it in snapshot.answers })
            require(snapshot.answers.all { (cardId, answer) -> cardId == answer.cardId })
            require(snapshot.timing.startedAtMillis >= 0)
            require(snapshot.answers.values.all { it.answeredAtMillis >= snapshot.timing.startedAtMillis })
            validateStage(snapshot)
        }

        private fun validateStage(snapshot: StudySessionSnapshot) {
            val endedAt = snapshot.timing.endedAtMillis
            val latestAnswer = snapshot.answers.values.maxOfOrNull { it.answeredAtMillis }
            require(endedAt == null || endedAt >= maxOf(snapshot.timing.startedAtMillis, latestAnswer ?: 0))
            when (snapshot.position.stage) {
                SessionStage.QUESTION -> {
                    require(endedAt == null)
                    require(snapshot.cardIds[snapshot.position.index] !in snapshot.answers)
                }
                SessionStage.REVEAL -> {
                    require(endedAt == null)
                    require(snapshot.cardIds[snapshot.position.index] in snapshot.answers)
                }
                SessionStage.COMPLETED -> {
                    require(endedAt != null)
                    require(snapshot.position.index == snapshot.cardIds.lastIndex)
                    require(snapshot.answers.keys.containsAll(snapshot.cardIds))
                }
                SessionStage.ABANDONED -> require(endedAt != null)
            }
        }
    }
}
