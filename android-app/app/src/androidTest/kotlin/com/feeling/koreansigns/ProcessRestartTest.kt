package com.feeling.koreansigns

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.domain.SessionStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runners.MethodSorters

/** Run each method separately, force-stop only .uitest between them, then run bVerify. */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class ProcessRestartTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Test
    fun aPrepareCommittedAnswerAndFavorite() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready }
        compose.runOnIdle { model.reset() }
        await {
            !model.state.value.busy &&
                model.state.value.library.history
                    .isEmpty()
        }
        compose.runOnIdle { model.start() }
        await { !model.state.value.busy && model.state.value.navigation.screen == Screen.STUDY }
        compose.runOnIdle { model.answer(RecallAnswer.NOT_YET) }
        await { !model.state.value.busy && model.state.value.navigation.screen == Screen.REVEAL }
        compose.runOnIdle { model.favorite() }
        await {
            !model.state.value.busy &&
                model.state.value.library.progress
                    .any { it.favorite }
        }
        assertEquals(
            1,
            model.state.value.study.session
                ?.answers
                ?.size,
        )
    }

    @Test
    fun bVerifyCommittedStateAfterFreshProcess() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready }
        // A fresh process shows the intro first; without finished onboarding it continues to the start screen.
        await { model.state.value.navigation.screen == Screen.WELCOME }
        val active =
            model.state.value.library.history
                .single { it.stage == SessionStage.REVEAL }
        assertEquals(
            RecallAnswer.NOT_YET,
            active.answers.values
                .single()
                .answer,
        )
        val card = active.currentCard
        assertTrue(
            model.state.value.library.progress
                .single { it.cardId == card }
                .favorite,
        )
        compose.runOnIdle { model.start() }
        await { !model.state.value.busy && model.state.value.navigation.screen == Screen.REVEAL }
        assertEquals(
            active.id,
            model.state.value.study.session
                ?.id,
        )
        assertEquals(card, model.currentCard()?.content?.id)
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000L, condition)
}
