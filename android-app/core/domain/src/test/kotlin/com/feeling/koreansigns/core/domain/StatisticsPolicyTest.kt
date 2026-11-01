package com.feeling.koreansigns.core.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class StatisticsPolicyTest {
    @Test
    fun `category totals exclude unpublished and orphan progress and avoid division by zero`() {
        val first = ContentCard(CardId("exit"), "출구", "chul-gu", CategoryId.TRANSPORT, 0, "exit.jpg")
        val hidden = first.copy(id = CardId("hidden"), published = false)
        val progress = listOf(first.id, hidden.id, CardId("deleted")).map { CardProgress(it, mastered = true) }
        val counts = StatisticsPolicy.categories(listOf(first, hidden), progress)
        assertEquals(1, counts.single { it.category == CategoryId.TRANSPORT }.total)
        assertEquals(1, counts.single { it.category == CategoryId.TRANSPORT }.mastered)
        assertEquals(1f, counts.single { it.category == CategoryId.TRANSPORT }.fraction)
        assertEquals(0f, counts.single { it.category == CategoryId.FOOD }.fraction)
    }

    @Test
    fun `empty history has seven zero days and no fabricated streak`() {
        val result = StatisticsPolicy.summarize(emptyList(), 0, ZoneId.of("UTC"))
        assertEquals(0, result.streakDays)
        assertEquals(7, result.days.size)
        assertEquals(0, result.todayCards)
    }

    @Test
    fun `unique cards and streak respect local midnight`() {
        val first = session("first", "2026-10-27T14:59:00Z")
        val second = session("second", "2026-10-27T15:01:00Z")
        val now = Instant.parse("2026-10-27T16:00:00Z").toEpochMilli()
        val result = StatisticsPolicy.summarize(listOf(first, second), now, ZoneId.of("Asia/Seoul"))
        assertEquals(1, result.todayCards)
        assertEquals(1, result.weekCards)
        assertEquals(2, result.streakDays)
        assertEquals(2, result.completedSessions)
    }

    @Test
    fun `DST day length does not split one local day`() {
        val first = session("first", "2026-11-01T05:30:00Z")
        val second = session("second", "2026-11-01T06:30:00Z")
        val now = Instant.parse("2026-11-01T08:00:00Z").toEpochMilli()
        val result = StatisticsPolicy.summarize(listOf(first, second), now, ZoneId.of("America/New_York"))
        assertEquals(1, result.streakDays)
        assertEquals(2, result.days.last().answers)
    }

    private fun session(
        id: String,
        time: String,
    ): StudySession {
        val timestamp = Instant.parse(time).toEpochMilli()
        val card = CardId("exit")
        return StudySession
            .start(SessionId(id), listOf(card), timestamp)
            .answer(card, RecallAnswer.I_KNOW, AnswerInput.BUTTON, timestamp)
            .next(timestamp)
    }
}
