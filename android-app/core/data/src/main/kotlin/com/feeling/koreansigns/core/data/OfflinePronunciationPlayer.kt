package com.feeling.koreansigns.core.data

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.feeling.koreansigns.core.domain.AudioPlaybackState
import com.feeling.koreansigns.core.domain.AudioPlaybackStatus
import com.feeling.koreansigns.core.domain.AudioSource
import com.feeling.koreansigns.core.domain.PronunciationPlayerPort
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflinePronunciationPlayer
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : PronunciationPlayerPort {
        private var player: ExoPlayer? = null
        private var generation = 0
        private val playback = MutableStateFlow(AudioPlaybackState())
        override val state: StateFlow<AudioPlaybackState> = playback

        override suspend fun play(source: AudioSource): Result<Unit> =
            withContext(Dispatchers.Main.immediate) {
                runCatching {
                    require(source.verified) { "Unverified audio" }
                    stop()
                    val requestGeneration = generation
                    playback.value = AudioPlaybackState(AudioPlaybackStatus.LOADING, provider = source.provider)
                    player =
                        ExoPlayer.Builder(context).build().apply {
                            setAudioAttributes(AudioAttributes.DEFAULT, true)
                            setHandleAudioBecomingNoisy(true)
                            addListener(
                                object : Player.Listener {
                                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                                        if (requestGeneration != generation) return
                                        if (isPlaying) {
                                            playback.value = playback.value.copy(status = AudioPlaybackStatus.PLAYING)
                                        }
                                    }

                                    override fun onPlaybackStateChanged(playbackState: Int) {
                                        if (requestGeneration == generation && playbackState == Player.STATE_ENDED) {
                                            playback.value = playback.value.copy(status = AudioPlaybackStatus.IDLE)
                                        }
                                    }

                                    override fun onPlayWhenReadyChanged(
                                        playWhenReady: Boolean,
                                        reason: Int,
                                    ) {
                                        if (
                                            requestGeneration == generation &&
                                            !playWhenReady &&
                                            reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS
                                        ) {
                                            playback.value = playback.value.copy(status = AudioPlaybackStatus.IDLE)
                                        }
                                    }

                                    override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) {
                                        if (
                                            requestGeneration == generation &&
                                            playbackSuppressionReason != Player.PLAYBACK_SUPPRESSION_REASON_NONE
                                        ) {
                                            playback.value = playback.value.copy(status = AudioPlaybackStatus.IDLE)
                                        }
                                    }

                                    override fun onPlayerError(error: PlaybackException) {
                                        if (requestGeneration == generation) {
                                            playback.value = playback.value.copy(status = AudioPlaybackStatus.ERROR)
                                        }
                                    }
                                },
                            )
                            setMediaItem(MediaItem.fromUri("asset:///${source.assetPath}"))
                            prepare()
                            play()
                        }
                }.onFailure {
                    if (it is CancellationException) throw it
                    playback.value = playback.value.copy(status = AudioPlaybackStatus.ERROR)
                }
            }

        override suspend fun stop() =
            withContext(Dispatchers.Main.immediate) {
                generation++
                player?.release()
                player = null
                playback.value = AudioPlaybackState()
            }
    }
