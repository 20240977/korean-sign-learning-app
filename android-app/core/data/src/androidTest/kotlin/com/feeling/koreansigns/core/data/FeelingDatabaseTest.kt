package com.feeling.koreansigns.core.data

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.feeling.koreansigns.core.data.db.CardProgressEntity
import com.feeling.koreansigns.core.data.db.ContentCardEntity
import com.feeling.koreansigns.core.data.db.FeelingDatabase
import com.feeling.koreansigns.core.data.db.toDomain
import com.feeling.koreansigns.core.domain.AnswerInput
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.PersistAnswerCommand
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.domain.SessionAnswer
import com.feeling.koreansigns.core.domain.SessionId
import com.feeling.koreansigns.core.domain.SessionStage
import com.feeling.koreansigns.core.domain.StudySession
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeelingDatabaseTest {
    private lateinit var database: FeelingDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, FeelingDatabase::class.java).build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun contentCrudAndCascadeAreConsistent() =
        runTest {
            database.contentDao().upsertCards(listOf(card("exit")))
            assertEquals(
                "exit",
                database
                    .contentDao()
                    .get("exit")
                    ?.card
                    ?.id,
            )
            database.contentDao().deleteAll()
            assertEquals(null, database.contentDao().get("exit"))
        }

    @Test
    fun duplicateAnswerIsPersistedExactlyOnce() =
        runTest {
            val card = card("exit")
            database.contentDao().upsertCards(listOf(card))
            val sessionDao = database.sessionDao()
            val progressDao = database.progressDao()
            val sessionAdapter = RoomSessionAdapter(database, sessionDao, progressDao)
            val progressAdapter =
                RoomLearningProgressAdapter(
                    database = database,
                    progressDao = progressDao,
                    sessionDao = sessionDao,
                    clock = { 2_000L },
                )
            val sessionId = SessionId("session-1")
            val cardId = CardId("exit")
            sessionAdapter.create(StudySession.start(sessionId, listOf(cardId), 1_000L))
            val command =
                PersistAnswerCommand(
                    sessionId = sessionId,
                    answer = SessionAnswer(cardId, RecallAnswer.I_KNOW, AnswerInput.BUTTON, 1_100L),
                )

            val results =
                listOf(
                    async { progressAdapter.recordAnswer(command) },
                    async { progressAdapter.recordAnswer(command) },
                ).awaitAll()

            assertEquals(1, results.count { it.inserted })
            assertEquals(1, progressDao.get("exit")?.seenCount)
            assertEquals(1, progressAdapter.observeProgress().first().size)
            sessionAdapter.complete(sessionId, 1_200L)
            database.contentDao().upsertCards(listOf(card.copy(korean = "수정된 출구")))
            val restored = requireNotNull(sessionDao.get(sessionId.value)).toDomain()
            assertEquals(SessionStage.COMPLETED, restored.stage)
            assertEquals(1, restored.answers.size)
            assertEquals(1, progressDao.completedKnownSessionCount("exit"))
            assertEquals(1, progressDao.get("exit")?.seenCount)
        }

    @Test
    fun deletingCardRemovesOrphanProgressFromObservedReviewData() =
        runTest {
            database.contentDao().upsertCards(listOf(card("exit")))
            database.progressDao().upsert(progress("exit", seenCount = 2))
            assertEquals(
                listOf("exit"),
                database
                    .progressDao()
                    .observeAll()
                    .first()
                    .map { it.cardId },
            )

            database.contentDao().deleteAll()

            assertEquals(emptyList<CardProgressEntity>(), database.progressDao().observeAll().first())
        }

    @Test
    fun progressFlowEmitsOnlyTheCommittedTransactionState() =
        runTest {
            database.contentDao().upsertCards(listOf(card("exit")))
            database.progressDao().upsert(progress("exit", seenCount = 0))
            val initialEmission = CompletableDeferred<Unit>()
            val adapter =
                RoomLearningProgressAdapter(
                    database = database,
                    progressDao = database.progressDao(),
                    sessionDao = database.sessionDao(),
                    clock = { 2_000L },
                )
            val emissions =
                async {
                    adapter
                        .observeProgress()
                        .onEach { initialEmission.complete(Unit) }
                        .take(2)
                        .toList()
                }
            initialEmission.await()

            database.withTransaction {
                database.progressDao().upsert(progress("exit", seenCount = 1))
                database.progressDao().upsert(progress("exit", seenCount = 2))
            }

            val observed = emissions.await()
            assertEquals(listOf(0, 2), observed.map { rows -> rows.sumOf { it.seenCount } })
        }

    private fun card(id: String) =
        ContentCardEntity(
            id = id,
            korean = "출구",
            romanization = "chul-gu",
            categoryId = "TRANSPORT",
            sortOrder = 0,
            imageAsset = "images/$id.jpg",
            contentVersion = 1,
            published = true,
        )

    private fun progress(
        id: String,
        seenCount: Int,
    ) = CardProgressEntity(
        cardId = id,
        lastAnswer = RecallAnswer.NOT_YET.name,
        seenCount = seenCount,
        mastered = false,
        favorite = false,
        lastSeenAtMillis = 1_000L,
        favoritedAtMillis = null,
    )
}
