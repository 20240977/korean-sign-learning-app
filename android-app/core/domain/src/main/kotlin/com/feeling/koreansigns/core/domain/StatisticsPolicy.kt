package com.feeling.koreansigns.core.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DailyActivity(
    val date: LocalDate,
    val answers: Int,
)

data class ActivitySummary(
    val todayCards: Int,
    val weekCards: Int,
    val streakDays: Int,
    val completedSessions: Int,
    val days: List<DailyActivity>,
)

object StatisticsPolicy {
    private const val WEEK = 7

    fun categories(
        cards: List<ContentCard>,
        progress: List<CardProgress>,
    ): List<CategoryProgress> =
        CategoryId.entries.map { category ->
            val ids = cards.filter { it.published && it.category == category }.map { it.id }.toSet()
            val mastered =
                progress
                    .filter { it.mastered && it.cardId in ids }
                    .map { it.cardId }
                    .toSet()
                    .size
            CategoryProgress(category, ids.size, mastered)
        }

    fun summarize(
        sessions: List<StudySession>,
        nowMillis: Long,
        zone: ZoneId,
    ): ActivitySummary {
        val today = date(nowMillis, zone)
        val answers = sessions.flatMap { it.answers.values }.filter { it.answeredAtMillis <= nowMillis }
        val grouped = answers.groupBy { date(it.answeredAtMillis, zone) }
        val days =
            (WEEK - 1 downTo 0).map { offset ->
                val day = today.minusDays(offset.toLong())
                DailyActivity(day, grouped[day].orEmpty().size)
            }
        var cursor = if (grouped[today].isNullOrEmpty()) today.minusDays(1) else today
        var streak = 0
        while (!grouped[cursor].isNullOrEmpty()) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return ActivitySummary(
            grouped[today]
                .orEmpty()
                .map { it.cardId }
                .distinct()
                .size,
            answers
                .filter { date(it.answeredAtMillis, zone) >= today.minusDays((WEEK - 1).toLong()) }
                .map { it.cardId }
                .distinct()
                .size,
            streak,
            sessions.count { it.stage == SessionStage.COMPLETED },
            days,
        )
    }

    private fun date(
        millis: Long,
        zone: ZoneId,
    ): LocalDate = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
}

data class CategoryProgress(
    val category: CategoryId,
    val total: Int,
    val mastered: Int,
) {
    val fraction: Float get() = if (total == 0) 0f else mastered.toFloat() / total
}
