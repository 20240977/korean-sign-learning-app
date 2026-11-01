package com.feeling.koreansigns

import android.os.SystemClock
import android.view.WindowManager
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.AudioPlaybackStatus
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.VoiceProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PharmacyPronunciationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Test
    fun speakerPlaysWholePharmacyClipWithEveryPreferredProvider() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready }
        val original = model.state.value.library.settings
        try {
            compose.runOnUiThread {
                compose.activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                model.settings { it.copy(locale = LocaleTag("en")) }
                model.selectCard(
                    model.state.value.library.cards
                        .single { it.content.id.value == "pharmacy" }
                        .content.id,
                )
            }
            VoiceProvider.entries.forEach { provider ->
                compose.runOnUiThread {
                    model.settings {
                        it.copy(
                            playback = it.playback.copy(voiceProvider = provider),
                        )
                    }
                }
                await {
                    !model.state.value.busy && model.state.value.library.settings.playback.voiceProvider == provider
                }
                val start = SystemClock.elapsedRealtime()
                compose.onNodeWithContentDescription("Play pronunciation").performScrollTo().performClick()
                await { model.playback.value.status == AudioPlaybackStatus.PLAYING }
                assertEquals(VoiceProvider.LEGACY, model.playback.value.provider)
                await { model.playback.value.status == AudioPlaybackStatus.IDLE }
                assertTrue("Clip stopped before padded speech completed", SystemClock.elapsedRealtime() - start >= 1000)
                assertNull(model.state.value.error)
                assertEquals(
                    "pharmacy",
                    model
                        .currentCard()
                        ?.content
                        ?.id
                        ?.value,
                )
            }
        } finally {
            compose.runOnUiThread { model.settings { original } }
            await { !model.state.value.busy }
        }
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000, condition)
}
