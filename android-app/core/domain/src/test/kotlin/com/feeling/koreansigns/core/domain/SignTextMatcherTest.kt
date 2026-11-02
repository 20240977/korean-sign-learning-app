package com.feeling.koreansigns.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SignTextMatcherTest {
    private fun card(
        id: String,
        korean: String,
        order: Int,
    ) = ContentCard(CardId(id), korean, "roman", CategoryId.DAILY, order, "images/$id.jpg")

    private val cards =
        listOf(
            card("pharmacy", "약국", 0),
            card("exit", "출구", 1),
            card("emergency", "비상구", 2),
            card("bus-stop", "버스 정류장", 3),
            card("no-smoking", "금연", 4),
        )

    @Test
    fun exactLineMatchWinsAndSpacingIsIgnored() {
        val result = SignTextMatcher.match(listOf("버스정류장", "  "), cards)
        assertEquals(listOf("bus-stop"), result.map { it.id.value })
    }

    @Test
    fun cardTextInsideLongerSignIsFound() {
        val result = SignTextMatcher.match(listOf("온누리 약국 24시"), cards)
        assertEquals("pharmacy", result.first().id.value)
    }

    @Test
    fun exactMatchesComeBeforeContainedMatches() {
        val result = SignTextMatcher.match(listOf("비상구", "금연 구역"), cards)
        assertEquals(listOf("emergency", "no-smoking"), result.map { it.id.value })
    }

    @Test
    fun unknownOrEmptyTextGivesNoMatch() {
        assertTrue(SignTextMatcher.match(listOf("백반 전문점"), cards).isEmpty())
        assertTrue(SignTextMatcher.match(emptyList(), cards).isEmpty())
        assertTrue(SignTextMatcher.match(listOf("!!!"), cards).isEmpty())
    }

    @Test
    fun normalizeKeepsHangulAndDigitsOnly() {
        assertEquals("버스정류장24", SignTextMatcher.normalize(" 버스 정류장·24 "))
    }
}
