package com.feeling.koreansigns.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningPoliciesTest {
    @Test
    fun `identifiers and translations enforce invariants`() {
        listOf("", "Seoul", "a b", "a--b", "-a").forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) { CardId(invalid) }
        }
        assertThrows(IllegalArgumentException::class.java) { SessionId(" ") }
        assertThrows(IllegalArgumentException::class.java) { LocaleTag("en_US") }
        assertThrows(IllegalArgumentException::class.java) { CardTranslation("", "Explanation") }
        assertEquals("zh-CN", LocaleTag("zh-cn").value)
    }

    @Test
    fun `selection prioritizes explicit category and stable sort`() {
        val cards = listOf(card("b", CategoryId.FOOD, 2), card("a", CategoryId.TRANSPORT), card("c", CategoryId.FOOD))
        val selected =
            SessionSelectionPolicy.select(
                cards,
                SessionSize.SHORT,
                CategoryId.FOOD,
                setOf(CategoryId.TRANSPORT),
                true,
            )
        assertEquals(listOf(CardId("c"), CardId("b")), selected)
    }

    @Test
    fun `first session uses interests but later sessions use all published cards`() {
        val cards =
            listOf(
                card("food", CategoryId.FOOD),
                card("train", CategoryId.TRANSPORT),
                card("draft", published = false),
            )
        assertEquals(
            listOf(CardId("food")),
            SessionSelectionPolicy.select(
                cards,
                SessionSize.SHORT,
                interests = setOf(CategoryId.FOOD),
                firstSession = true,
            ),
        )
        assertEquals(
            2,
            SessionSelectionPolicy
                .select(
                    cards,
                    SessionSize.SHORT,
                    interests = setOf(CategoryId.FOOD),
                ).size,
        )
        assertThrows(NoCardsAvailable::class.java) {
            SessionSelectionPolicy.select(cards, SessionSize.SHORT, CategoryId.SAFETY)
        }
        assertThrows(InvalidSetSize::class.java) { SessionSize(7) }
    }

    @Test
    fun `mastery requires two distinct completed sessions and latest known answer`() {
        val one = SessionId("one")
        val two = SessionId("two")
        assertFalse(MasteryPolicy.isMastered(RecallAnswer.I_KNOW, listOf(one, one)))
        assertTrue(MasteryPolicy.isMastered(RecallAnswer.I_KNOW, listOf(one, two)))
        assertFalse(MasteryPolicy.isMastered(RecallAnswer.NOT_YET, listOf(one, two)))
        assertFalse(MasteryPolicy.isMastered(null, listOf(one, two)))
    }

    @Test
    fun `recent is unique bounded and moves existing card to front`() {
        val history = (0..100).map { CardId("card-$it") }
        val recent = RecentPolicy.reveal(history, CardId("card-50"))
        assertEquals(100, recent.size)
        assertEquals(CardId("card-50"), recent.first())
        assertEquals(100, recent.distinct().size)
    }

    @Test
    fun `locale resolution is exact then base then English and explicit missing`() {
        val english = CardTranslation("Exit", "Way out")
        val japanese = CardTranslation("出口", "駅の外へ出る場所です。")
        val copies = mapOf(LocaleTag("en") to english, LocaleTag("ja") to japanese)
        assertEquals(japanese, LocaleResolutionPolicy.resolve(LocaleTag("ja-JP"), copies))
        assertEquals(english, LocaleResolutionPolicy.resolve(LocaleTag("fr"), copies))
        assertThrows(MissingTranslation::class.java) { LocaleResolutionPolicy.resolve(LocaleTag("fr"), emptyMap()) }
    }

    @Test
    fun `audio fallback excludes missing unsupported and corrupt sources`() {
        val typecast = AudioSource(VoiceProvider.TYPECAST, "audio/t.mp3", "audio/mpeg", verified = false)
        val badMime = AudioSource(VoiceProvider.TYPECAST, "audio/t.ogg", "audio/ogg", verified = true)
        val gemini = AudioSource(VoiceProvider.GEMINI, "audio/g.wav", "audio/wav", verified = true)
        val legacy = AudioSource(VoiceProvider.LEGACY, "audio/l.mp3", "audio/mpeg", verified = true)
        assertEquals(
            gemini,
            AudioSourceResolutionPolicy.resolve(
                VoiceProvider.TYPECAST,
                listOf(typecast, badMime, legacy, gemini),
            ),
        )
        assertEquals(legacy, AudioSourceResolutionPolicy.resolve(VoiceProvider.LEGACY, listOf(legacy, gemini)))
        assertNull(AudioSourceResolutionPolicy.resolve(VoiceProvider.TYPECAST, listOf(typecast)))
        assertNull(AudioSourceResolutionPolicy.resolve(VoiceProvider.TYPECAST, listOf(badMime)))
    }

    private fun card(
        id: String,
        category: CategoryId = CategoryId.FOOD,
        order: Int = 0,
        published: Boolean = true,
    ) = ContentCard(CardId(id), "간판", "gan-pan", category, order, "images/$id.jpg", published)
}
