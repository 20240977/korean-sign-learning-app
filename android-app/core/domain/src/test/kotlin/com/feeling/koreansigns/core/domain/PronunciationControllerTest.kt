package com.feeling.koreansigns.core.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PronunciationControllerTest {
    private val primary = AudioSource(VoiceProvider.TYPECAST, "audio/a.mp3", "audio/mpeg", true)
    private val legacy = AudioSource(VoiceProvider.LEGACY, "audio/b.mp3", "audio/mpeg", true)

    @Test
    fun `immediate failure falls back and excludes unverified or duplicate assets`() =
        runBlocking {
            val player = FakePlayer(failImmediately = true)
            val controller = PronunciationController(player)
            val unsafe = primary.copy(provider = VoiceProvider.GEMINI, assetPath = "audio/unsafe.wav", verified = false)
            assertTrue(controller.play(VoiceProvider.TYPECAST, listOf(primary, primary, unsafe, legacy)).isSuccess)
            assertEquals(listOf(primary, legacy), player.attempts)
        }

    @Test
    fun `late errors exhaust each candidate once and stop prevents replay`() =
        runBlocking {
            val player = FakePlayer()
            val controller = PronunciationController(player)
            controller.play(VoiceProvider.TYPECAST, listOf(primary, legacy))
            player.state.value = AudioPlaybackState(AudioPlaybackStatus.ERROR)
            assertTrue(controller.retryAfterError().isSuccess)
            assertEquals(listOf(primary, legacy), player.attempts)
            player.state.value = AudioPlaybackState(AudioPlaybackStatus.ERROR)
            assertTrue(controller.retryAfterError().isFailure)
            controller.stop()
            assertTrue(controller.retryAfterError().isSuccess)
            assertEquals(2, player.attempts.size)
        }

    @Test
    fun `cancellation does not start another recording`() =
        runBlocking {
            val player = FakePlayer(cancel = true)
            val controller = PronunciationController(player)
            val failure =
                runCatching {
                    controller.play(
                        VoiceProvider.TYPECAST,
                        listOf(primary, legacy),
                    )
                }.exceptionOrNull()
            assertTrue(failure is CancellationException)
            assertEquals(listOf(primary), player.attempts)
        }

    private class FakePlayer(
        val failImmediately: Boolean = false,
        val cancel: Boolean = false,
    ) : PronunciationPlayerPort {
        override val state = MutableStateFlow(AudioPlaybackState())
        val attempts = mutableListOf<AudioSource>()

        override suspend fun play(source: AudioSource): Result<Unit> {
            attempts += source
            state.value = AudioPlaybackState(AudioPlaybackStatus.PLAYING)
            return when {
                cancel -> Result.failure(CancellationException("cancelled"))
                failImmediately && attempts.size == 1 -> Result.failure(IllegalStateException("corrupt"))
                else -> Result.success(Unit)
            }
        }

        override suspend fun stop() {
            state.value = AudioPlaybackState()
        }
    }
}
