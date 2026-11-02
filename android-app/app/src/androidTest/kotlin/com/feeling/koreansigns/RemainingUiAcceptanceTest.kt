package com.feeling.koreansigns

import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.ReviewFilter
import com.feeling.koreansigns.core.domain.VoiceProvider
import com.feeling.koreansigns.core.ui.FeelingTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RemainingUiAcceptanceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Before
    fun prepare() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready && !model.state.value.busy }
        compose.runOnIdle { model.reset() }
        await { model.state.value.ready && !model.state.value.busy }
    }

    @Test
    fun emptyNotYetReviewShowsExactEmptyState() {
        compose.runOnIdle {
            model.reviewFilter(ReviewFilter.NOT_YET)
            model.navigate(Screen.REVIEW)
        }
        compose.onNodeWithText("Nothing here yet. Learn signs or save a favorite to see it here.").assertIsDisplayed()
    }

    @Test
    fun emptyFavoritesReviewShowsExactEmptyState() {
        compose.runOnIdle {
            model.reviewFilter(ReviewFilter.FAVORITES)
            model.navigate(Screen.REVIEW)
        }
        compose.onNodeWithText("Nothing here yet. Learn signs or save a favorite to see it here.").assertIsDisplayed()
    }

    @Test
    fun settingsEnableDownloadedProviderAndDisableMissingProvider() {
        val state = model.state.value
        assertEquals(
            12,
            state.library.cards.count { card ->
                card.audioSources.any { it.provider == VoiceProvider.GEMINI && it.verified }
            },
        )
        compose.runOnUiThread {
            compose.activity.setContent {
                FeelingTheme { SettingsScreen(state, model) }
            }
        }
        compose.onNodeWithText("GEMINI · 12 downloaded").assertIsEnabled()
        val withoutGemini =
            state.copy(
                library =
                    state.library.copy(
                        cards =
                            state.library.cards.map { card ->
                                card.copy(
                                    audioSources = card.audioSources.filter { it.provider != VoiceProvider.GEMINI },
                                )
                            },
                    ),
            )
        compose.runOnUiThread {
            compose.activity.setContent {
                FeelingTheme { SettingsScreen(withoutGemini, model) }
            }
        }
        compose.onNodeWithText("GEMINI · 0 downloaded").assertIsNotEnabled()
        compose.onNodeWithText("TYPECAST · 20 downloaded").assertIsEnabled()
    }

    @Test
    fun choosingCategoryStartsThatCategoryInsteadOfResumingAnotherSession() {
        compose.runOnIdle { model.start() }
        await { model.state.value.study.session != null && !model.state.value.busy }
        compose.runOnIdle { model.answer(com.feeling.koreansigns.core.domain.RecallAnswer.I_KNOW) }
        await { !model.state.value.busy }
        val first = requireNotNull(model.state.value.study.session).id
        compose.runOnIdle { model.start(com.feeling.koreansigns.core.domain.CategoryId.SAFETY) }
        await {
            model.state.value.study.session
                ?.id != first &&
                !model.state.value.busy
        }
        val safety =
            model.state.value.library.cards
                .filter { it.content.category == com.feeling.koreansigns.core.domain.CategoryId.SAFETY }
                .map { it.content.id }
        assertEquals(
            true,
            model.state.value.study.session
                ?.cardIds
                ?.all { it in safety },
        )
        // The generic entry point still resumes the session that is now active.
        val active = requireNotNull(model.state.value.study.session).id
        compose.runOnIdle { model.start() }
        await { !model.state.value.busy }
        assertEquals(
            active,
            model.state.value.study.session
                ?.id,
        )
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000L, condition)
}
