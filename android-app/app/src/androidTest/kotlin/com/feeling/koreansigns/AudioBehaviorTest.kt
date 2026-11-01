package com.feeling.koreansigns

import android.os.SystemClock
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.AudioPlaybackStatus
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.RecallAnswer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AudioBehaviorTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Before
    fun prepare() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready && !model.state.value.busy }
        command { model.reset() }
    }

    @Test
    fun autoplayOffDoesNotStartPronunciation() {
        command {
            model.settings {
                it.copy(
                    analyticsConsent = true,
                    playback = it.playback.copy(autoplayEnabled = false),
                )
            }
        }
        command { model.start(CategoryId.SAFETY) }
        command { model.answer(RecallAnswer.NOT_YET) }
        SystemClock.sleep(250)
        assertEquals(0, model.analyticsSnapshot().count { it.name == "pronunciation_played" })
        assertEquals(AudioPlaybackStatus.IDLE, model.playback.value.status)
    }

    @Test
    fun autoplayOnStartsOnceAndDoesNotRestartAfterRecreation() {
        command {
            model.settings {
                it.copy(
                    analyticsConsent = true,
                    playback = it.playback.copy(autoplayEnabled = true),
                )
            }
        }
        command { model.start(CategoryId.SAFETY) }
        command { model.answer(RecallAnswer.NOT_YET) }
        await { model.analyticsSnapshot().count { it.name == "pronunciation_played" } == 1 }
        command { model.stopAudio() }
        compose.activityRule.scenario.recreate()
        await { model.state.value.ready }
        var restarted = false
        repeat(30) {
            restarted = restarted || model.playback.value.status == AudioPlaybackStatus.PLAYING
            SystemClock.sleep(50)
        }
        assertFalse(restarted)
    }

    @Test
    fun changingCardAndLeavingStopsThePreviousPlayback() {
        val first = model.state.value.library.cards[0]
        val second = model.state.value.library.cards[1]
        compose.runOnIdle { model.selectCard(first.content.id) }
        command { model.play() }
        await { model.playback.value.status == AudioPlaybackStatus.PLAYING }
        compose.runOnIdle { model.selectCard(second.content.id) }
        await { model.playback.value.status == AudioPlaybackStatus.IDLE }
        command { model.play() }
        await { model.playback.value.status == AudioPlaybackStatus.PLAYING }
        assertEquals(second.content.id, model.currentCard()?.content?.id)
        compose.runOnIdle { model.navigate(Screen.HOME) }
        await { model.playback.value.status == AudioPlaybackStatus.IDLE }
    }

    private fun command(block: () -> Unit) {
        compose.runOnIdle(block)
        await { !model.state.value.busy }
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000L, condition)
}
