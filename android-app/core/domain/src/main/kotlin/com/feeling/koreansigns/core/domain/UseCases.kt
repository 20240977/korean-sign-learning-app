package com.feeling.koreansigns.core.domain

import kotlinx.coroutines.flow.Flow

fun interface ObserveCatalogUseCase {
    operator fun invoke(): Flow<List<LearningCard>>
}

fun interface SelectLocaleUseCase {
    suspend operator fun invoke(locale: LocaleTag): Result<Unit>
}

fun interface UpdateInterestsUseCase {
    suspend operator fun invoke(interests: Set<CategoryId>): Result<Unit>
}

fun interface StartSessionUseCase {
    suspend operator fun invoke(command: StartSessionCommand): Result<StudySession>
}

fun interface ObserveActiveSessionUseCase {
    operator fun invoke(): Flow<StudySession?>
}

fun interface AnswerCardUseCase {
    suspend operator fun invoke(command: AnswerCardCommand): Result<AnswerResult>
}

fun interface ChangeAnswerUseCase {
    suspend operator fun invoke(command: ChangeAnswerCommand): Result<AnswerResult>
}

fun interface AdvanceSessionUseCase {
    suspend operator fun invoke(sessionId: SessionId): Result<StudySession>
}

fun interface LeaveSessionUseCase {
    suspend operator fun invoke(sessionId: SessionId): Result<StudySession>
}

fun interface CompleteSessionUseCase {
    suspend operator fun invoke(sessionId: SessionId): Result<StudySession>
}

fun interface ToggleFavoriteUseCase {
    suspend operator fun invoke(cardId: CardId): Result<Boolean>
}

fun interface ObserveReviewCardsUseCase {
    operator fun invoke(filter: ReviewFilter): Flow<List<ReviewCard>>
}

fun interface ObserveProgressUseCase {
    operator fun invoke(): Flow<LearningProgressSummary>
}

fun interface SelectVoiceProviderUseCase {
    suspend operator fun invoke(provider: VoiceProvider): Result<Unit>
}

fun interface PlayPronunciationUseCase {
    suspend operator fun invoke(cardId: CardId): Result<Unit>
}

fun interface StopPronunciationUseCase {
    suspend operator fun invoke(): Result<Unit>
}

fun interface ResetLearningDataUseCase {
    suspend operator fun invoke(): Result<Unit>
}
