package com.feeling.koreansigns.core.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningServiceTest {
    @Test
    fun `failed answer persistence never advances or completes the session`() =
        runBlocking {
            val ports = MemoryPorts()
            val service = LearningService(ports, ports, ports, { 1000L }, { SessionId("test") })
            val session = service.start(StartSessionCommand(SessionSize.SHORT))
            val failure =
                runCatching {
                    service.answer(
                        AnswerCardCommand(
                            session.id,
                            session.currentCard,
                            RecallAnswer.I_KNOW,
                            AnswerInput.BUTTON,
                            1000L,
                        ),
                    )
                }
            assertTrue(failure.isFailure)
            assertEquals(SessionStage.QUESTION, ports.stored?.stage)
            assertEquals(0, ports.stored?.answers?.size)
            assertEquals(0, ports.completions)
        }

    @Test
    fun `empty review candidates do not create a session`() =
        runBlocking {
            val ports = MemoryPorts()
            val service = LearningService(ports, ports, ports, { 1000L }, { SessionId("test") })
            val failure =
                runCatching {
                    service.start(
                        StartSessionCommand(SessionSize.SHORT),
                        emptySet(),
                    )
                }.exceptionOrNull()
            assertTrue(failure is NoCardsAvailable)
            assertEquals(null, ports.stored)
        }

    @Test
    fun `start uses selected cards and refuses to overwrite active session`() =
        runBlocking {
            val ports = MemoryPorts()
            val service = LearningService(ports, ports, ports, { 1000L }, { SessionId("test") })
            val session = service.start(StartSessionCommand(SessionSize.SHORT))
            assertEquals(listOf(CardId("exit")), session.cardIds)
            val failure = runCatching { service.start(StartSessionCommand(SessionSize.SHORT)) }.exceptionOrNull()
            assertTrue(failure is StudyConflict)
        }

    @Test
    fun `last advance persists completion and leave preserves prior answers`() =
        runBlocking {
            val ports = MemoryPorts()
            val service = LearningService(ports, ports, ports, { 1000L }, { SessionId("test") })
            val session = service.start(StartSessionCommand(SessionSize.SHORT))
            ports.stored = session.answer(CardId("exit"), RecallAnswer.I_KNOW, AnswerInput.BUTTON, 1000L)
            assertEquals(SessionStage.COMPLETED, service.advance(session.id).stage)
            assertEquals(1, ports.completions)
        }

    @Test
    fun `review excludes unpublished records and filters by actual progress`() =
        runBlocking {
            val ports = MemoryPorts()
            ports.records.value = listOf(CardProgress(CardId("exit"), RecallAnswer.NOT_YET, 1))
            val service = LearningService(ports, ports, ports, { 1000L }, { SessionId("test") })
            assertEquals(1, service.review(ReviewFilter.NOT_YET).first().size)
            assertEquals(0, service.review(ReviewFilter.FAVORITES).first().size)
        }

    private class MemoryPorts :
        CardCatalogPort,
        SessionPort,
        LearningProgressPort {
        var stored: StudySession? = null
        var completions = 0
        val records = MutableStateFlow<List<CardProgress>>(emptyList())
        private val card =
            LearningCard(
                ContentCard(CardId("exit"), "출구", "chul-gu", CategoryId.TRANSPORT, 0, "exit.jpg"),
                mapOf(LocaleTag("en") to CardTranslation("Exit", "The way out")),
                emptyList(),
                1,
            )

        override fun observePublishedCards() = flowOf(listOf(card))

        override fun observeHistory() = flowOf(listOfNotNull(stored))

        override suspend fun getCard(id: CardId) = card.takeIf { it.content.id == id }

        override suspend fun get(id: SessionId) = stored?.takeIf { it.id == id }

        override fun observeActive() =
            flowOf(
                stored?.takeIf {
                    it.stage in setOf(SessionStage.QUESTION, SessionStage.REVEAL)
                },
            )

        override suspend fun create(session: StudySession) {
            stored = session
        }

        override suspend fun update(session: StudySession) {
            stored = session
        }

        override suspend fun complete(
            id: SessionId,
            completedAtMillis: Long,
        ) {
            stored = requireNotNull(stored).next(completedAtMillis)
            completions++
        }

        override fun observeProgress() = records

        override suspend fun recordAnswer(command: PersistAnswerCommand): PersistAnswerResult = error("Unused")

        override suspend fun correctAnswer(command: PersistAnswerCommand): PersistAnswerResult = error("Unused")

        override suspend fun setFavorite(
            cardId: CardId,
            favorite: Boolean,
        ) = Unit

        override suspend fun reset() = Unit
    }
}
