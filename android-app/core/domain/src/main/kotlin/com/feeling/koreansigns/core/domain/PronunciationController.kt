package com.feeling.koreansigns.core.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Bounded fallback for synchronous failures and asynchronous player ERROR notifications. */
class PronunciationController(
    private val player: PronunciationPlayerPort,
) {
    private val commands = Mutex()
    private var remaining = emptyList<AudioSource>()

    suspend fun play(
        preferred: VoiceProvider,
        sources: List<AudioSource>,
    ): Result<Unit> =
        commands.withLock {
            remaining = ordered(preferred, sources)
            next()
        }

    suspend fun retryAfterError(): Result<Unit> =
        commands.withLock {
            if (player.state.value.status == AudioPlaybackStatus.ERROR) next() else Result.success(Unit)
        }

    suspend fun stop() =
        commands.withLock {
            remaining = emptyList()
            player.stop()
        }

    private suspend fun next(): Result<Unit> {
        var result: Result<Unit> = Result.failure(IllegalStateException("No playable offline recording"))
        while (remaining.isNotEmpty()) {
            val candidate = remaining.first()
            remaining = remaining.drop(1)
            result = player.play(candidate)
            val failure = result.exceptionOrNull()
            if (failure is CancellationException) throw failure
            if (result.isSuccess) break
        }
        return result
    }

    private fun ordered(
        preferred: VoiceProvider,
        sources: List<AudioSource>,
    ): List<AudioSource> {
        val candidates = sources.distinctBy { it.assetPath }.toMutableList()
        val result = mutableListOf<AudioSource>()
        var selected = AudioSourceResolutionPolicy.resolve(preferred, candidates)
        while (selected != null) {
            result += selected
            candidates.remove(selected)
            selected = AudioSourceResolutionPolicy.resolve(preferred, candidates)
        }
        return result
    }
}
