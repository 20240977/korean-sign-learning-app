@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feeling.koreansigns.core.domain.AudioPlaybackStatus
import com.feeling.koreansigns.core.domain.VoiceProvider
import com.feeling.koreansigns.LocalizedText as Text

@Composable
fun PronunciationButton(
    model: FeelingViewModel,
    preferred: VoiceProvider?,
) {
    val playback by model.playback.collectAsStateWithLifecycle()
    val provider = playback.provider ?: preferred
    TextButton(
        onClick = { model.play() },
        enabled = preferred != null && playback.status != AudioPlaybackStatus.LOADING,
    ) {
        Text("▶ Play pronunciation · ${provider ?: "Unavailable"}")
    }
    when (playback.status) {
        AudioPlaybackStatus.LOADING -> Text("Loading audio…")
        AudioPlaybackStatus.PLAYING -> Text("Playing pronunciation")
        AudioPlaybackStatus.ERROR -> Text("Audio unavailable. Please retry pronunciation.")
        AudioPlaybackStatus.IDLE -> Unit
    }
}
