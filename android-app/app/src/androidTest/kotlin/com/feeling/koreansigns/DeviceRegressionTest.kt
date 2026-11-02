package com.feeling.koreansigns

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.Density
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.feeling.koreansigns.core.domain.AnswerInput
import com.feeling.koreansigns.core.domain.AudioPlaybackStatus
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.domain.SessionStage
import com.feeling.koreansigns.core.ui.FeelingTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Runs only in the separate .uitest application; never resets the user's normal debug app. */
class DeviceRegressionTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Before
    fun prepareIsolatedApp() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest")) { "Use -PdeviceTest for destructive test fixtures" }
        await { model.state.value.ready && !model.state.value.busy }
        compose.runOnUiThread { model.reset() }
        await {
            !model.state.value.busy &&
                model.state.value.library.progress
                    .isEmpty() &&
                model.state.value.library.settings.locale.value == "en"
        }
    }

    @Test
    fun categoryButtonsAndLeaveConfirmationWork() {
        click("Get started")
        await { model.state.value.navigation.screen == Screen.INTERESTS }
        click("Transport")
        click("Continue")
        await { model.state.value.navigation.screen == Screen.TUTORIAL }
        click("Feeling")
        await { model.state.value.navigation.screen == Screen.HOME }
        click("TRANSPORT")
        await { model.state.value.navigation.dialog == Dialog.CATEGORY }
        click("10 cards")
        await { !model.state.value.busy && model.state.value.library.settings.sessionSize.value == 10 }
        assertEquals(10, model.state.value.library.settings.sessionSize.value)
        click("Start learning")
        await { model.state.value.navigation.screen == Screen.STUDY }
        assertEquals(
            10,
            model.state.value.study.session
                ?.cardIds
                ?.size,
        )
        click("Close session")
        compose.onNodeWithText("Cancel").performClick()
        await { model.state.value.navigation.dialog == null }
        assertEquals(Screen.STUDY, model.state.value.navigation.screen)
        click("Close session")
        compose.onNodeWithText("Confirm").performClick()
        await { model.state.value.navigation.screen == Screen.HOME }
        compose.onNodeWithText("Progress").performClick()
        await { model.state.value.navigation.screen == Screen.PROGRESS }
        compose.onNodeWithText("Learn").performClick()
        await { model.state.value.navigation.screen == Screen.HOME }
    }

    @Test
    fun settingsLanguageAboutAndResetButtonsWork() {
        click("Settings")
        click("한국어")
        await { model.state.value.library.settings.locale.value == "ko" && !model.state.value.busy }
        compose.onNodeWithText("발음 자동 재생").assertExists()
        click("日本語")
        await { model.state.value.library.settings.locale.value == "ja" && !model.state.value.busy }
        click("中文")
        await { model.state.value.library.settings.locale.value == "zh-Hans" && !model.state.value.busy }
        click("EN")
        await { model.state.value.library.settings.locale.value == "en" && !model.state.value.busy }
        click("Auto-play pronunciation")
        await { !model.state.value.busy }
        compose.onNodeWithText("Auto-play pronunciation").assertIsOn()
        click("Anonymous analytics (no transmission in this build)")
        await { !model.state.value.busy }
        compose.onNodeWithText("Anonymous analytics (no transmission in this build)").assertIsOn()
        click("About Feeling")
        await { model.state.value.navigation.screen == Screen.ABOUT }
        click("Settings")
        click("Reset learning data")
        compose.onNodeWithText("Cancel").performClick()
        await { model.state.value.navigation.dialog == null }
        assertTrue(model.state.value.library.settings.analyticsConsent)
        click("Reset learning data")
        compose.onNodeWithText("Confirm").performClick()
        await { model.state.value.navigation.screen == Screen.WELCOME && !model.state.value.busy }
        assertTrue(
            model.state.value.library.progress
                .isEmpty(),
        )
        assertEquals(false, model.state.value.library.settings.analyticsConsent)
    }

    @Test
    fun favoriteCorrectionPlaybackAndReviewButtonsWork() {
        click("Feeling")
        click("Start / resume learning")
        click("✕ NOT YET")
        click("☆ Add favorite")
        await { !model.state.value.busy }
        click("★ Saved favorite")
        await { !model.state.value.busy }
        assertTrue(
            model.state.value.library.progress
                .none { it.favorite },
        )
        click("☆ Add favorite")
        click("Change answer")
        await { !model.state.value.busy }
        assertEquals(
            RecallAnswer.I_KNOW,
            model.state.value.study.session
                ?.answers
                ?.values
                ?.single()
                ?.answer,
        )
        click("Change answer")
        val play = compose.onNodeWithContentDescription("Play pronunciation")
        play.performScrollTo().performClick()
        await { model.playback.value.status == AudioPlaybackStatus.PLAYING }
        click("Close session")
        compose.onNodeWithText("Confirm").performClick()
        await { model.state.value.navigation.screen == Screen.HOME }
        compose.onNodeWithText("Review").performClick()
        click("FAVORITES")
        val card = model.reviewCards().single()
        click(card.content.korean)
        click("Back to Review")
        click("RECENT")
        assertTrue(model.reviewCards().any { it.content.id == card.content.id })
        click("NOT YET")
        click("Review a set (1 available)")
        await { model.state.value.navigation.screen == Screen.STUDY }
        click("✓ I KNOW")
        click("See results")
        click("Review now")
        await { model.state.value.navigation.screen == Screen.REVIEW }
    }

    @Test
    fun physicalSwipesPersistTheCorrectDirections() {
        compose.runOnIdle { model.start() }
        await { model.state.value.navigation.screen == Screen.STUDY }
        compose.onNodeWithContentDescription("Korean sign to recognize").performTouchInput { swipeLeft() }
        await { model.state.value.navigation.screen == Screen.REVEAL }
        assertEquals(
            RecallAnswer.I_KNOW,
            model.state.value.study.session
                ?.answers
                ?.values
                ?.last()
                ?.answer,
        )
        click("Next sign")
        await { model.state.value.navigation.screen == Screen.STUDY }
        compose.onNodeWithContentDescription("Korean sign to recognize").performTouchInput { swipeRight() }
        await { model.state.value.navigation.screen == Screen.REVEAL }
        val answer =
            model.state.value.study.session
                ?.answers
                ?.values
                ?.last()
        assertEquals(RecallAnswer.NOT_YET, answer?.answer)
        assertEquals(AnswerInput.SWIPE, answer?.input)
        screenshot("swipe-right-reveal")
    }

    @Test
    fun reducedMotionDisablesCardRotationAndStillAnswers() {
        assertFalse(android.animation.ValueAnimator.areAnimatorsEnabled())
        compose.runOnUiThread { model.start() }
        await { model.state.value.navigation.screen == Screen.STUDY }
        compose.onNodeWithTag("study-photo-reduced-motion").assertIsDisplayed()

        compose.onNodeWithContentDescription("Korean sign to recognize").performTouchInput { swipeLeft() }

        await { model.state.value.navigation.screen == Screen.REVEAL }
        assertEquals(
            RecallAnswer.I_KNOW,
            model.state.value.study.session
                ?.answers
                ?.values
                ?.single()
                ?.answer,
        )
    }

    @Test
    fun everyPackagedRecordingStartsWithoutFallback() {
        var count = 0
        model.state.value.library.cards.forEach { card ->
            card.audioSources.forEach { source ->
                compose.runOnIdle { model.selectCard(card.content.id) }
                compose.runOnIdle {
                    model.settings {
                        it.copy(
                            playback = it.playback.copy(voiceProvider = source.provider),
                        )
                    }
                }
                await { !model.state.value.busy }
                compose.runOnIdle { model.play() }
                await { model.playback.value.status == AudioPlaybackStatus.PLAYING }
                assertEquals(source.provider, model.playback.value.provider)
                compose.runOnIdle { model.stopAudio() }
                await { model.playback.value.status == AudioPlaybackStatus.IDLE }
                count++
            }
        }
        assertEquals(112, count)
    }

    @Test
    fun buttonsCompleteFiveCardsAndRecreationPreservesSummary() {
        click("Skip")
        click("✓ I KNOW")
        click("Start my first set")
        await { model.state.value.navigation.screen == Screen.STUDY }
        repeat(5) { index ->
            click(if (index % 2 == 0) "✓ I KNOW" else "✕ NOT YET")
            await { model.state.value.navigation.screen == Screen.REVEAL }
            click(if (index == 4) "See results" else "Next sign")
            await { !model.state.value.busy }
        }
        compose.onNodeWithText("Set complete!").assertIsDisplayed()
        assertEquals(
            5,
            model.state.value.study.session
                ?.answers
                ?.size,
        )
        assertEquals(
            SessionStage.COMPLETED,
            model.state.value.study.session
                ?.stage,
        )
        screenshot("summary-five-buttons")
        compose.activityRule.scenario.recreate()
        await { model.state.value.ready }
        compose.onNodeWithText("Set complete!").assertIsDisplayed()
        assertEquals(
            5,
            model.state.value.study.session
                ?.answers
                ?.size,
        )
    }

    @Test
    fun duplicateInputCorrectionAndReviewCardSurviveRecreation() {
        compose.runOnUiThread { model.start() }
        await { model.state.value.navigation.screen == Screen.STUDY }
        compose.runOnUiThread { repeat(10) { model.answer(RecallAnswer.I_KNOW, AnswerInput.BUTTON) } }
        await {
            !model.state.value.busy &&
                model.state.value.library.progress
                    .isNotEmpty()
        }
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
        compose.runOnUiThread { model.correct() }
        await { !model.state.value.busy }
        assertEquals(
            RecallAnswer.NOT_YET,
            model.state.value.study.session
                ?.answers
                ?.values
                ?.single()
                ?.answer,
        )
        val id = requireNotNull(model.currentCard()).content.id
        compose.runOnUiThread { model.selectCard(id) }
        compose.activityRule.scenario.recreate()
        await { model.state.value.ready }
        assertEquals(id, model.state.value.study.selectedCard)
        assertEquals(id, model.currentCard()?.content?.id)
    }

    @Test
    fun largeFontFourLanguagesKeepOnboardingAndSettingsReachable() {
        compose.runOnUiThread {
            compose.activity.setContent {
                val density = LocalDensity.current.density
                CompositionLocalProvider(LocalDensity provides Density(density, 2f)) {
                    FeelingTheme { FeelingApp(model.state.collectAsStateWithLifecycle().value, model) }
                }
            }
        }
        listOf("en", "ko", "ja", "zh-Hans").forEach { locale ->
            compose.runOnUiThread { model.settings { it.copy(locale = LocaleTag(locale)) } }
            await { !model.state.value.busy && model.state.value.library.settings.locale.value == locale }
            val start = model.state.value.library.interfaceCopy["Get started"] ?: "Get started"
            compose.onNodeWithText(start).performScrollTo().assertIsDisplayed()
            screenshot("welcome-$locale-font200")
            compose.runOnUiThread { model.navigate(Screen.SETTINGS) }
            val reset = model.state.value.library.interfaceCopy["Reset learning data"] ?: "Reset learning data"
            compose.onNodeWithText(reset).performScrollTo().assertIsDisplayed()
            screenshot("settings-$locale-font200")
            compose.runOnUiThread { model.navigate(Screen.WELCOME) }
        }
    }

    @Test
    fun verifiedAudioPlaysAndStopsOnBackground() {
        val card =
            model.state.value.library.cards
                .first()
        compose.runOnUiThread {
            model.selectCard(card.content.id)
            model.play()
        }
        await { model.playback.value.status == AudioPlaybackStatus.PLAYING }
        compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        compose.waitUntil(TIMEOUT) { model.playback.value.status == AudioPlaybackStatus.IDLE }
        compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
    }

    @Test
    fun namedSwitchAndAccessibilityAnswerActionsWork() {
        compose.runOnUiThread { model.navigate(Screen.SETTINGS) }
        compose
            .onNodeWithText("Haptic feedback")
            .performScrollTo()
            .assertIsOn()
            .performClick()
        await { !model.state.value.busy }
        compose.onNodeWithText("Haptic feedback").assertIsOff()
        compose.runOnUiThread { model.start() }
        await { model.state.value.navigation.screen == Screen.STUDY }
        val name = "Korean sign to recognize"
        val actions =
            compose
                .onNodeWithContentDescription(
                    name,
                ).fetchSemanticsNode()
                .config[SemanticsActions.CustomActions]
        assertEquals(2, actions.size)
        assertTrue(actions.first().label.isNotBlank())
        compose.runOnUiThread { actions.first().action() }
        await { !model.state.value.busy }
        assertEquals(
            RecallAnswer.I_KNOW,
            model.state.value.study.session
                ?.answers
                ?.values
                ?.single()
                ?.answer,
        )
    }

    @Test
    fun allCardsRenderAndReportMemory() {
        val start = android.os.SystemClock.elapsedRealtime()
        model.state.value.library.cards.forEach { card ->
            compose.runOnUiThread { model.selectCard(card.content.id) }
            compose.waitForIdle()
            assertEquals(card.content.id, model.currentCard()?.content?.id)
            assertEquals(null, model.state.value.error)
        }
        val elapsed = android.os.SystemClock.elapsedRealtime() - start
        val memory =
            android.os.Debug
                .MemoryInfo()
                .also { android.os.Debug.getMemoryInfo(it) }
        InstrumentationRegistry.getInstrumentation().sendStatus(
            0,
            Bundle().apply {
                val count = model.state.value.library.cards.size
                putString("stream", "$count-card navigation: ${elapsed}ms; totalPss=${memory.totalPss}KB\n")
            },
        )
        assertTrue(memory.totalPss > 0)
        val cache = requireNotNull(coil3.SingletonImageLoader.get(compose.activity).memoryCache)
        assertTrue(cache.size <= cache.maxSize)
        val selected = model.state.value.study.selectedCard
        compose.runOnUiThread {
            compose.activity.application.onTrimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
        }
        assertEquals(0L, cache.size)
        assertEquals(selected, model.state.value.study.selectedCard)
        screenshot("last-card-stress")
    }

    private fun click(text: String) {
        await { !model.state.value.busy }
        val fixed = setOf("✓ I KNOW", "✕ NOT YET", "Start my first set", "Next sign", "See results", "Back to Review")
        val node = compose.onNodeWithText(text)
        if (text !in fixed && text !in setOf("Feeling", "Settings")) node.performScrollTo()
        node.assertIsDisplayed().performClick()
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(TIMEOUT, condition)

    private fun screenshot(name: String) {
        val file = File(compose.activity.getExternalFilesDir("evidence"), "$name.png")
        file.outputStream().use {
            compose
                .onRoot()
                .captureToImage()
                .asAndroidBitmap()
                .compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private companion object {
        const val TIMEOUT = 30_000L
    }
}
