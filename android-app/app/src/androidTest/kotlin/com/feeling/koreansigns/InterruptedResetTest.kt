package com.feeling.koreansigns

import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.RecallAnswer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Execute the two stages separately, with am force-stop .uitest between them. */
class InterruptedResetTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Test
    fun prepareInterruptedReset() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        compose.runOnUiThread {
            compose.activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        await { model.state.value.ready }
        compose.runOnIdle { model.reset() }
        await { model.state.value.ready && !model.state.value.busy }
        compose.runOnIdle { model.start() }
        await { !model.state.value.busy }
        compose.runOnIdle { model.answer(RecallAnswer.NOT_YET) }
        await { !model.state.value.busy }
        compose.runOnIdle { model.settings { it.copy(analyticsConsent = true) } }
        await { !model.state.value.busy && model.state.value.library.settings.analyticsConsent }
        SQLiteDatabase
            .openDatabase(
                compose.activity.getDatabasePath("feeling.db").absolutePath,
                null,
                SQLiteDatabase.OPEN_READWRITE,
            ).use { db ->
                db.execSQL(
                    "CREATE TRIGGER interrupt_reset BEFORE DELETE ON card_progress " +
                        "BEGIN SELECT RAISE(ABORT, 'interrupted reset'); END",
                )
                try {
                    compose.runOnIdle { model.reset() }
                    await { !model.state.value.busy && model.state.value.resetPending }
                    assertFalse(model.state.value.ready)
                    assertTrue(model.state.value.library.settings.analyticsConsent)
                } finally {
                    db.execSQL("DROP TRIGGER IF EXISTS interrupt_reset")
                }
            }
    }

    @Test
    fun verifyResetRecoveredAfterProcessRestart() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready }
        assertFalse(model.state.value.resetPending)
        assertEquals(Screen.WELCOME, model.state.value.navigation.screen)
        assertTrue(
            model.state.value.library.progress
                .isEmpty(),
        )
        assertTrue(
            model.state.value.library.history
                .isEmpty(),
        )
        assertFalse(model.state.value.library.settings.analyticsConsent)
        assertEquals(100, model.state.value.library.cards.size)
        compose.runOnIdle { model.start() }
        await { !model.state.value.busy && model.state.value.navigation.screen == Screen.STUDY }
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000L, condition)
}
