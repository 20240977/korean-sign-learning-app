package com.feeling.koreansigns.core.domain

data class LearningCard(
    val content: ContentCard,
    val translations: Map<LocaleTag, CardTranslation>,
    val audioSources: List<AudioSource>,
    val contentVersion: Int,
) {
    init {
        require(translations.isNotEmpty())
        require(contentVersion > 0)
    }
}

data class StartSessionCommand(
    val requestedSize: SessionSize,
    val category: CategoryId? = null,
    val interests: Set<CategoryId> = emptySet(),
    val firstSession: Boolean = false,
)

data class AnswerCardCommand(
    val sessionId: SessionId,
    val cardId: CardId,
    val answer: RecallAnswer,
    val input: AnswerInput,
    val answeredAtMillis: Long,
)

data class ChangeAnswerCommand(
    val sessionId: SessionId,
    val cardId: CardId,
    val answer: RecallAnswer,
    val changedAtMillis: Long,
)

data class PersistAnswerCommand(
    val sessionId: SessionId,
    val answer: SessionAnswer,
)

data class PersistAnswerResult(
    val session: StudySession,
    val progress: CardProgress,
    val inserted: Boolean,
)

data class AnswerResult(
    val session: StudySession,
    val progress: CardProgress,
    val duplicate: Boolean,
)

enum class ReviewFilter { NOT_YET, FAVORITES, RECENT }

data class ReviewCard(
    val card: LearningCard,
    val progress: CardProgress,
)

data class LearningProgressSummary(
    val seenCards: Int,
    val knownCards: Int,
    val masteredCards: Int,
    val completedSessions: Int,
) {
    init {
        require(seenCards >= 0)
        require(knownCards in 0..seenCards)
        require(masteredCards in 0..knownCards)
        require(completedSessions >= 0)
    }
}

data class UserSettings(
    val locale: LocaleTag = LocaleTag("en"),
    val interests: Set<CategoryId> = emptySet(),
    val sessionSize: SessionSize = SessionSize.SHORT,
    val playback: PlaybackPreferences = PlaybackPreferences(),
    val analyticsConsent: Boolean = false,
)

data class PlaybackPreferences(
    val hapticsEnabled: Boolean = true,
    val autoplayEnabled: Boolean = false,
    val voiceProvider: VoiceProvider = VoiceProvider.TYPECAST,
)

enum class AudioPlaybackStatus { IDLE, LOADING, PLAYING, ERROR }

data class AudioPlaybackState(
    val status: AudioPlaybackStatus = AudioPlaybackStatus.IDLE,
    val cardId: CardId? = null,
    val provider: VoiceProvider? = null,
)

data class AnalyticsEvent(
    val name: String,
    val properties: Map<String, String> = emptyMap(),
) {
    init {
        require(name.isNotBlank())
    }
}
