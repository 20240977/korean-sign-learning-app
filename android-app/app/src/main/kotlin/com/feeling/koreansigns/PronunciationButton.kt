@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feeling.koreansigns.core.domain.AudioPlaybackStatus
import com.feeling.koreansigns.core.domain.InterfaceLocalization
import com.feeling.koreansigns.core.domain.VoiceProvider
import com.feeling.koreansigns.LocalizedText as Text

@Composable
fun PronunciationButton(
    model: FeelingViewModel,
    preferred: VoiceProvider?,
    korean: String,
) {
    val playback by model.playback.collectAsStateWithLifecycle()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(korean, modifier = Modifier.weight(1f, fill = false), style = MaterialTheme.typography.headlineLarge)
        IconButton(
            onClick = { model.play() },
            enabled = preferred != null && playback.status != AudioPlaybackStatus.LOADING,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                painterResource(R.drawable.ic_pronunciation),
                contentDescription = InterfaceLocalization.translate("Play pronunciation", LocalInterfaceCopy.current),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
    when (playback.status) {
        AudioPlaybackStatus.LOADING -> Text("Loading audio…")
        AudioPlaybackStatus.PLAYING -> Text("Playing pronunciation")
        AudioPlaybackStatus.ERROR -> Text("Audio unavailable. Please retry pronunciation.")
        AudioPlaybackStatus.IDLE -> Unit
    }
}
