package com.feeling.koreansigns

import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.AnswerInput
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.domain.ReviewFilter
import com.feeling.koreansigns.core.domain.SessionStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AnalyticsIntegrationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Before
    fun prepare() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready }
        command { model.reset() }
    }

    @Test
    fun consentOffAndRevocationClearActualLearningEvents() {
        command { model.start(CategoryId.SAFETY) }
        command { model.answer(RecallAnswer.NOT_YET) }
        assertTrue(model.analyticsSnapshot().isEmpty())
        command { model.settings { it.copy(analyticsConsent = true) } }
        command { model.correct() }
        assertEquals(1, count("answer_changed"))
        command { model.settings { it.copy(analyticsConsent = false) } }
        await { model.analyticsSnapshot().isEmpty() }
        command { model.advance() }
        assertTrue(model.analyticsSnapshot().isEmpty())
    }

    @Test
    fun committedEventsAreOrderedAndDuplicateCommandsDoNotDuplicateEvents() {
        command { model.settings { it.copy(analyticsConsent = true) } }
        command { model.start(CategoryId.SAFETY) }
        await { count("card_presented") == 1 }
        val names = model.analyticsSnapshot().map { it.name }
        assertTrue(names.indexOf("session_started") < names.indexOf("card_presented"))
        repeat(3) { command { model.answer(RecallAnswer.NOT_YET) } }
        assertEquals(1, count("card_answered"))
        database().use { db ->
            db.rawQuery("SELECT COUNT(*) FROM session_answer", null).use {
                assertTrue(it.moveToFirst())
                assertEquals(1, it.getInt(0))
            }
        }
        // SAFETY has 20 cards, so finish the 5-card set before repeating the final advance.
        command { model.advance() }
        while (model.state.value.study.session
                ?.let { it.index < it.cardIds.lastIndex } == true
        ) {
            command { model.answer(RecallAnswer.NOT_YET) }
            command { model.advance() }
        }
        command { model.answer(RecallAnswer.NOT_YET) }
        repeat(3) { command { model.advance() } }
        assertEquals(
            SessionStage.COMPLETED,
            model.state.value.study.session
                ?.stage,
        )
        assertEquals(1, count("session_completed"))
        command { model.reset() }
        await { model.analyticsSnapshot().isEmpty() }
    }

    @Test
    fun failedDatabaseCommitDoesNotEmitAnswerEvent() {
        command { model.settings { it.copy(analyticsConsent = true) } }
        command { model.start(CategoryId.SAFETY) }
        database().use { db ->
            db.execSQL(
                "CREATE TRIGGER analytics_failure BEFORE INSERT ON card_progress " +
                    "BEGIN SELECT RAISE(ABORT, 'test'); END",
            )
            try {
                command { model.answer(RecallAnswer.NOT_YET) }
                assertEquals(0, count("card_answered"))
                assertEquals(Screen.STUDY, model.state.value.navigation.screen)
            } finally {
                db.execSQL("DROP TRIGGER analytics_failure")
            }
        }
        command { model.answer(RecallAnswer.NOT_YET) }
        assertEquals(1, count("card_answered"))
    }

    @Test
    fun rapidStartAndMixedInputRaceCreateOneSessionAndOneAnswer() {
        compose.runOnIdle { repeat(10) { model.start(CategoryId.FOOD) } }
        await { !model.state.value.busy && model.state.value.navigation.screen == Screen.STUDY }
        database().use { db ->
            db.rawQuery("SELECT COUNT(*) FROM study_session WHERE status IN ('QUESTION', 'REVEAL')", null).use {
                assertTrue(it.moveToFirst())
                assertEquals(1, it.getInt(0))
            }
        }
        compose.runOnIdle {
            model.answer(RecallAnswer.I_KNOW, AnswerInput.SWIPE)
            model.answer(RecallAnswer.NOT_YET, AnswerInput.BUTTON)
        }
        await { !model.state.value.busy }
        val answer = requireNotNull(model.state.value.study.session).answers.values.single()
        assertEquals(RecallAnswer.I_KNOW, answer.answer)
        assertEquals(AnswerInput.SWIPE, answer.input)
    }

    @Test
    fun repeatedCorrectionsPreserveFavoriteAndUpdateReviewImmediately() {
        command { model.start(CategoryId.SAFETY) }
        command { model.answer(RecallAnswer.NOT_YET) }
        val cardId = requireNotNull(model.currentCard()).content.id
        command { model.favorite() }
        await {
            model.state.value.library.progress
                .single { it.cardId == cardId }
                .favorite
        }
        model.reviewFilter(ReviewFilter.NOT_YET)
        await {
            model
                .reviewCards()
                .single()
                .content.id == cardId
        }
        repeat(3) { command { model.correct() } }
        val progress =
            model.state.value.library.progress
                .single { it.cardId == cardId }
        assertTrue(progress.favorite)
        assertEquals(RecallAnswer.I_KNOW, progress.lastAnswer)
        database().use { db ->
            db.rawQuery("SELECT COUNT(*) FROM session_answer WHERE card_id = ?", arrayOf(cardId.value)).use {
                assertTrue(it.moveToFirst())
                assertEquals(1, it.getInt(0))
            }
        }
    }

    private fun count(name: String) = model.analyticsSnapshot().count { it.name == name }

    private fun command(block: () -> Unit) {
        compose.runOnIdle(block)
        await { !model.state.value.busy }
    }

    private fun database() =
        SQLiteDatabase.openDatabase(
            compose.activity.getDatabasePath("feeling.db").absolutePath,
            null,
            SQLiteDatabase.OPEN_READWRITE,
        )

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000L, condition)
}
