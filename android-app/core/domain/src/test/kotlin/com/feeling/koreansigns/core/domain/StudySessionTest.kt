package com.feeling.koreansigns.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StudySessionTest {
    private val first = CardId("seoul-station")
    private val second = CardId("exit")

    @Test
    fun `rejects empty and duplicate decks`() {
        assertThrows(IllegalArgumentException::class.java) { session(emptyList()) }
        assertThrows(IllegalArgumentException::class.java) { session(listOf(first, first)) }
    }

    @Test
    fun `answer reveals and next advances without losing answer`() {
        val revealed = session().answer(first, RecallAnswer.I_KNOW, AnswerInput.SWIPE, 1100)
        assertEquals(SessionStage.REVEAL, revealed.stage)
        assertEquals(first, revealed.currentCard)
        val next = revealed.next(1200)
        assertEquals(second, next.currentCard)
        assertEquals(SessionStage.QUESTION, next.stage)
        assertEquals(RecallAnswer.I_KNOW, next.answers.getValue(first).answer)
    }

    @Test
    fun `duplicate answer is idempotent and correction is explicit`() {
        val revealed = session().answer(first, RecallAnswer.I_KNOW, AnswerInput.BUTTON, 1100)
        assertEquals(revealed, revealed.answer(first, RecallAnswer.NOT_YET, AnswerInput.SWIPE, 1200))
        val corrected = revealed.changeAnswer(first, RecallAnswer.NOT_YET, 1300)
        assertEquals(1, corrected.answers.size)
        assertEquals(RecallAnswer.NOT_YET, corrected.answers.getValue(first).answer)
    }

    @Test
    fun `stale answer and next before reveal are rejected`() {
        assertThrows(StudyConflict::class.java) { session().next(1100) }
        val next = session().answer(first, RecallAnswer.I_KNOW, AnswerInput.BUTTON, 1100).next(1200)
        assertThrows(StudyConflict::class.java) {
            next.answer(first, RecallAnswer.I_KNOW, AnswerInput.BUTTON, 1300)
        }
    }

    @Test
    fun `last next completes exactly once`() {
        val completed = session(listOf(first)).answer(first, RecallAnswer.NOT_YET, AnswerInput.BUTTON, 1100).next(1200)
        assertEquals(SessionStage.COMPLETED, completed.stage)
        assertEquals(1200L, completed.endedAtMillis)
        assertEquals(completed, completed.next(1300))
        assertThrows(StudyConflict::class.java) {
            completed.changeAnswer(first, RecallAnswer.I_KNOW, 1300)
        }
    }

    @Test
    fun `abandon retains answers and prevents further input`() {
        val abandoned = session().answer(first, RecallAnswer.I_KNOW, AnswerInput.BUTTON, 1100).abandon(1200)
        assertEquals(1, abandoned.answers.size)
        assertEquals(SessionStage.ABANDONED, abandoned.stage)
        assertThrows(StudyConflict::class.java) { abandoned.next(1300) }
    }

    @Test
    fun `session owns defensive copies of its deck`() {
        val deck = mutableListOf(first, second)
        val original = session(deck)
        deck.clear()
        assertEquals(listOf(first, second), original.cardIds)
    }

    @Test
    fun `restore accepts valid state and rejects corrupt state`() {
        val revealed = session().answer(first, RecallAnswer.I_KNOW, AnswerInput.BUTTON, 1100)
        val snapshot =
            StudySessionSnapshot(
                id = revealed.id,
                cardIds = revealed.cardIds,
                position = SessionPosition(revealed.index, revealed.stage),
                answers = revealed.answers,
                timing = SessionTiming(revealed.startedAtMillis, revealed.endedAtMillis),
            )
        val restored = StudySession.restore(snapshot)
        assertEquals(SessionStage.REVEAL, restored.stage)
        assertEquals(first, restored.currentCard)
        assertThrows(IllegalArgumentException::class.java) {
            StudySession.restore(snapshot.copy(position = SessionPosition(1, SessionStage.REVEAL)))
        }
    }

    private fun session(deck: List<CardId> = listOf(first, second)) =
        StudySession.start(
            id = SessionId("session-1"),
            cards = deck,
            atMillis = 1000,
        )
}
