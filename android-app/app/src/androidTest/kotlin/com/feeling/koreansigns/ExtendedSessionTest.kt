package com.feeling.koreansigns

import android.view.WindowManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.SessionSize
import com.feeling.koreansigns.core.domain.SessionStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class ExtendedSessionTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Test
    fun threeTwentyCardSessionsCompleteWithoutDuplicateAnswers() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready }
        compose.runOnUiThread {
            compose.activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            model.reset()
        }
        await {
            !model.state.value.busy &&
                model.state.value.library.history
                    .isEmpty()
        }
        compose.runOnUiThread { model.settings { it.copy(sessionSize = SessionSize.EXTENDED) } }
        await { !model.state.value.busy && model.state.value.library.settings.sessionSize == SessionSize.EXTENDED }
        repeat(3) { sessionIndex ->
            compose.runOnUiThread { model.start(CategoryId.FOOD) }
            await { !model.state.value.busy && model.state.value.navigation.screen == Screen.STUDY }
            assertEquals(
                20,
                model.state.value.study.session!!
                    .cardIds.size,
            )
            repeat(20) { index ->
                compose.onNodeWithText("✕ NOT YET").assertIsDisplayed().performClick()
                await { !model.state.value.busy && model.state.value.navigation.screen == Screen.REVEAL }
                compose
                    .onNodeWithText(
                        if (index ==
                            19
                        ) {
                            "See results"
                        } else {
                            "Next sign"
                        },
                    ).assertIsDisplayed()
                    .performClick()
                await { !model.state.value.busy && model.state.value.navigation.screen != Screen.REVEAL }
                assertNull(model.state.value.error)
            }
            assertEquals(
                SessionStage.COMPLETED,
                model.state.value.study.session!!
                    .stage,
            )
            assertEquals(
                20,
                model.state.value.study.session!!
                    .answers.size,
            )
            await {
                model.state.value.library.history
                    .count { it.stage == SessionStage.COMPLETED } == sessionIndex + 1
            }
        }
        assertEquals(
            60,
            model.state.value.library.progress
                .sumOf { it.seenCount },
        )
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000, condition)
}
