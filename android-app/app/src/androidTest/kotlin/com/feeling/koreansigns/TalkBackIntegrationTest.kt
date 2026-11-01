package com.feeling.koreansigns

import android.view.accessibility.AccessibilityManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.AudioPlaybackStatus
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.RecallAnswer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TalkBackIntegrationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Test
    fun realTouchExplorationSuppressesAutoplayAndKeepsNamedControls() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready }
        val manager = compose.activity.getSystemService(AccessibilityManager::class.java)
        assertTrue("Run with TalkBack enabled", manager.isTouchExplorationEnabled)
        command { model.reset() }
        command { model.settings { it.copy(playback = it.playback.copy(autoplayEnabled = true)) } }
        command { model.start(CategoryId.SAFETY) }
        compose.onNodeWithContentDescription("Korean sign to recognize").assertIsDisplayed()
        command { model.answer(RecallAnswer.NOT_YET) }
        compose.onNodeWithText("비상구").assertIsDisplayed()
        compose.onNodeWithContentDescription("Play pronunciation").assertIsDisplayed()
        assertEquals(AudioPlaybackStatus.IDLE, model.playback.value.status)
    }

    private fun command(block: () -> Unit) {
        compose.runOnIdle(block)
        await { !model.state.value.busy }
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000L, condition)
}
