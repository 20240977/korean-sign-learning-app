package com.feeling.koreansigns.core.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface CardCatalogPort {
    fun observePublishedCards(): Flow<List<LearningCard>>

    suspend fun getCard(id: CardId): LearningCard?
}

interface LearningProgressPort {
    fun observeProgress(): Flow<List<CardProgress>>

    suspend fun recordAnswer(command: PersistAnswerCommand): PersistAnswerResult

    suspend fun correctAnswer(command: PersistAnswerCommand): PersistAnswerResult

    suspend fun setFavorite(
        cardId: CardId,
        favorite: Boolean,
    )

    suspend fun reset()
}

interface SessionPort {
    fun observeHistory(): Flow<List<StudySession>>

    suspend fun get(id: SessionId): StudySession?

    fun observeActive(): Flow<StudySession?>

    suspend fun create(session: StudySession)

    suspend fun update(session: StudySession)

    suspend fun complete(
        id: SessionId,
        completedAtMillis: Long,
    )
}

interface UserSettingsPort {
    val settings: Flow<UserSettings>

    suspend fun update(transform: (UserSettings) -> UserSettings)

    suspend fun reset()
}

interface PronunciationPlayerPort {
    val state: StateFlow<AudioPlaybackState>

    suspend fun play(source: AudioSource): Result<Unit>

    suspend fun stop()
}

fun interface AnalyticsPort {
    suspend fun track(event: AnalyticsEvent)
}

fun interface ClockPort {
    fun nowMillis(): Long
}

fun interface IdGeneratorPort {
    fun newSessionId(): SessionId
}

fun interface HapticPort {
    suspend fun accepted(answer: RecallAnswer)
}
