package com.feeling.koreansigns

import android.database.sqlite.SQLiteDatabase
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.data.OfflinePronunciationPlayer
import com.feeling.koreansigns.core.domain.AudioPlaybackStatus
import com.feeling.koreansigns.core.domain.PronunciationController
import com.feeling.koreansigns.core.domain.RecallAnswer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Fault injection is confined to the isolated .uitest application. */
class ExceptionRegressionTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Before
    fun prepare() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        compose.runOnUiThread {
            compose.activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        await { model.state.value.ready }
        compose.runOnIdle { model.reset() }
        await { model.state.value.ready && !model.state.value.busy }
    }

    @Test
    fun failedAnswerTransactionDoesNotAdvanceAndRetryWritesOnce() {
        compose.runOnIdle { model.start() }
        await { !model.state.value.busy && model.state.value.navigation.screen == Screen.STUDY }
        val card = model.currentCard()?.content?.id
        database().use { db ->
            db.execSQL(
                "CREATE TRIGGER fail_answer BEFORE INSERT ON card_progress " +
                    "BEGIN SELECT RAISE(ABORT, 'injected storage failure'); END",
            )
            try {
                compose.onNodeWithText("✕ NOT YET").performClick()
                await { !model.state.value.busy && model.state.value.error != null }
                assertEquals(Screen.STUDY, model.state.value.navigation.screen)
                assertEquals(card, model.currentCard()?.content?.id)
                assertTrue(
                    model.state.value.study.session
                        ?.answers
                        .orEmpty()
                        .isEmpty(),
                )
                db.rawQuery("SELECT COUNT(*) FROM session_answer", null).use {
                    assertTrue(it.moveToFirst())
                    assertEquals(0, it.getInt(0))
                }
            } finally {
                db.execSQL("DROP TRIGGER IF EXISTS fail_answer")
            }
        }
        compose.onNodeWithText("✕ NOT YET").performClick()
        await { !model.state.value.busy && model.state.value.navigation.screen == Screen.REVEAL }
        assertEquals(
            1,
            model.state.value.study.session
                ?.answers
                ?.size,
        )
        assertEquals(
            1,
            model.state.value.library.progress
                .single()
                .seenCount,
        )
    }

    @Test
    fun resetFailureBlocksCommandsAndRetryKeepsContent() {
        compose.runOnIdle { model.start() }
        await { !model.state.value.busy }
        compose.runOnIdle { model.answer(RecallAnswer.NOT_YET) }
        await { !model.state.value.busy }
        database().use { db ->
            db.execSQL(
                "CREATE TRIGGER fail_reset BEFORE DELETE ON card_progress " +
                    "BEGIN SELECT RAISE(ABORT, 'injected reset interruption'); END",
            )
            try {
                compose.runOnIdle { model.reset() }
                await { !model.state.value.busy && model.state.value.resetPending }
                assertFalse(model.state.value.ready)
                val session = model.state.value.study.session
                compose.runOnIdle { model.start() }
                assertEquals(session, model.state.value.study.session)
            } finally {
                db.execSQL("DROP TRIGGER IF EXISTS fail_reset")
            }
        }
        compose.onNodeWithText("Retry reset").performScrollTo().performClick()
        await { model.state.value.ready && !model.state.value.busy && !model.state.value.resetPending }
        assertEquals(Screen.WELCOME, model.state.value.navigation.screen)
        assertTrue(
            model.state.value.library.progress
                .isEmpty(),
        )
        assertEquals(100, model.state.value.library.cards.size)
    }

    @Test
    fun emptyAndCorruptActiveSessionsShowRecoveryErrorWithoutCrash() {
        listOf("[]", "{not-json").forEachIndexed { index, cardIdsJson ->
            database().use { db ->
                db.execSQL(
                    "INSERT INTO study_session " +
                        "(id, card_ids_json, current_index, status, started_at, completed_at) " +
                        "VALUES (?, ?, 0, 'QUESTION', 1000, NULL)",
                    arrayOf("corrupt-$index", cardIdsJson),
                )
            }

            compose.runOnIdle { model.start() }
            await { !model.state.value.busy && model.state.value.error != null }
            compose
                .onNodeWithText("Could not complete the action. Please retry.")
                .performScrollTo()
                .assertIsDisplayed()
            assertEquals(Screen.WELCOME, model.state.value.navigation.screen)

            database().use { db -> db.execSQL("DELETE FROM study_session WHERE id = ?", arrayOf("corrupt-$index")) }
        }
    }

    @Test
    fun missingAudioFallsBackAndExhaustionCanBeRetried() =
        runBlocking {
            val valid =
                model.state.value.library.cards
                    .first()
                    .audioSources
                    .first()
            val missing = valid.copy(assetPath = "content/audio/does-not-exist.wav")
            val player = OfflinePronunciationPlayer(compose.activity)
            val controller = PronunciationController(player)
            try {
                assertTrue(controller.play(valid.provider, listOf(missing, valid)).isSuccess)
                await { player.state.value.status == AudioPlaybackStatus.ERROR }
                assertTrue(controller.retryAfterError().isSuccess)
                await { player.state.value.status == AudioPlaybackStatus.PLAYING }
                controller.stop()
                assertTrue(controller.play(valid.provider, listOf(missing)).isSuccess)
                await { player.state.value.status == AudioPlaybackStatus.ERROR }
                assertTrue(controller.retryAfterError().isFailure)
                assertTrue(controller.play(valid.provider, listOf(valid)).isSuccess)
                await { player.state.value.status == AudioPlaybackStatus.PLAYING }
            } finally {
                controller.stop()
            }
        }

    @Test
    fun transientAudioFocusLossStopsPronunciation() {
        compose.runOnIdle {
            model.selectCard(
                model.state.value.library.cards
                    .first()
                    .content.id,
            )
        }
        compose.runOnIdle { model.play() }
        await { model.playback.value.status == AudioPlaybackStatus.PLAYING }
        val manager = compose.activity.getSystemService(AudioManager::class.java)
        val request =
            AudioFocusRequest
                .Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
                .setOnAudioFocusChangeListener { }
                .build()
        try {
            compose.runOnIdle {
                assertEquals(AudioManager.AUDIOFOCUS_REQUEST_GRANTED, manager.requestAudioFocus(request))
            }
            await { model.playback.value.status == AudioPlaybackStatus.IDLE }
            assertEquals(null, model.state.value.error)
        } finally {
            manager.abandonAudioFocusRequest(request)
            compose.runOnIdle { model.stopAudio() }
        }
    }

    private fun database(): SQLiteDatabase =
        SQLiteDatabase.openDatabase(
            compose.activity.getDatabasePath("feeling.db").absolutePath,
            null,
            SQLiteDatabase.OPEN_READWRITE,
        )

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000L, condition)
}
