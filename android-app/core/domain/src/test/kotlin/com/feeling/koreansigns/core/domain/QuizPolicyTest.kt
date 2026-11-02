package com.feeling.koreansigns.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizPolicyTest {
    private val cards =
        CategoryId.entries.flatMap { category ->
            (1..6).map { index ->
                ContentCard(
                    id = CardId("${category.name.lowercase()}-$index"),
                    korean = "간판$index",
                    romanization = "gan-pan",
                    category = category,
                    sortOrder = category.ordinal * 10 + index,
                    imagePath = "images/x.jpg",
                )
            }
        }

    @Test
    fun dailyQuizHasFiveDistinctQuestionsWithFourOptions() {
        val questions = QuizPolicy.questions(cards, seed = QuizPolicy.dailySeed(20_000))
        assertEquals(5, questions.size)
        assertEquals(5, questions.map { it.cardId }.distinct().size)
        questions.forEach {
            assertEquals(4, it.options.size)
            assertEquals(it.cardId, it.options[it.answerIndex])
        }
    }

    @Test
    fun sameSeedGivesSameQuizAndCategoryFilterIsRespected() {
        val first = QuizPolicy.questions(cards, seed = 42)
        assertEquals(first, QuizPolicy.questions(cards, seed = 42))
        val safety = QuizPolicy.questions(cards, category = CategoryId.SAFETY, seed = 42)
        assertTrue(safety.all { question -> cards.single { it.id == question.cardId }.category == CategoryId.SAFETY })
    }

    @Test
    fun distractorsPreferTheSameCategory() {
        val question = QuizPolicy.questions(cards, count = 1, category = CategoryId.FOOD, seed = 3).single()
        assertTrue(question.options.all { id -> cards.single { it.id == id }.category == CategoryId.FOOD })
    }

    @Test
    fun comboBonusGrowsAndCaps() {
        assertEquals(0, QuizPolicy.xpFor(0))
        assertEquals(10, QuizPolicy.xpFor(1))
        assertEquals(15, QuizPolicy.xpFor(2))
        assertEquals(30, QuizPolicy.xpFor(5))
        assertEquals(30, QuizPolicy.xpFor(9))
    }

    @Test
    fun levelAdvancesEveryHundredXp() {
        assertEquals(1, QuizProgress(totalXp = 99).level)
        assertEquals(2, QuizProgress(totalXp = 100).level)
        assertEquals(35, QuizProgress(totalXp = 235).xpIntoLevel)
    }
}
