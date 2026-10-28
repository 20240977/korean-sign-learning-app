package com.feeling.koreansigns.core.data.db

import com.feeling.koreansigns.core.domain.AnswerInput
import com.feeling.koreansigns.core.domain.AudioSource
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.CardProgress
import com.feeling.koreansigns.core.domain.CardTranslation
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.ContentCard
import com.feeling.koreansigns.core.domain.LearningCard
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.domain.ReviewStatus
import com.feeling.koreansigns.core.domain.SessionAnswer
import com.feeling.koreansigns.core.domain.SessionId
import com.feeling.koreansigns.core.domain.SessionPosition
import com.feeling.koreansigns.core.domain.SessionStage
import com.feeling.koreansigns.core.domain.SessionTiming
import com.feeling.koreansigns.core.domain.StudySession
import com.feeling.koreansigns.core.domain.StudySessionSnapshot
import com.feeling.koreansigns.core.domain.VoiceProvider
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val databaseJson = Json { ignoreUnknownKeys = true }

internal fun CardRecord.toDomain(): LearningCard =
    LearningCard(
        content =
            ContentCard(
                id = CardId(card.id),
                korean = card.korean,
                romanization = card.romanization,
                category = enumValueOf<CategoryId>(card.categoryId),
                sortOrder = card.sortOrder,
                imagePath = card.imageAsset,
                published = card.published,
            ),
        translations =
            translations.associate { translation ->
                LocaleTag(translation.localeTag) to
                    CardTranslation(
                        meaning = translation.meaning,
                        explanation = translation.explanation,
                        reviewStatus = enumValueOf<ReviewStatus>(translation.reviewStatus),
                    )
            },
        audioSources =
            audioAssets.map { audio ->
                AudioSource(
                    provider = enumValueOf<VoiceProvider>(audio.provider),
                    assetPath = audio.assetPath,
                    mimeType = audio.mimeType,
                    // The importer checks the hash and obtains duration from Android's media decoder.
                    verified = audio.durationMillis > 0 && audio.sha256.matches(Regex("[a-f0-9]{64}")),
                )
            },
        contentVersion = card.contentVersion,
    )

internal fun CardProgressEntity.toDomain(): CardProgress =
    CardProgress(
        cardId = CardId(cardId),
        lastAnswer = lastAnswer?.let { enumValueOf<RecallAnswer>(it) },
        seenCount = seenCount,
        favorite = favorite,
        lastSeenAtMillis = lastSeenAtMillis,
        mastered = mastered,
    )

internal fun SessionRecord.toDomain(): StudySession {
    val cardIds = databaseJson.decodeFromString<List<String>>(session.cardIdsJson).map(::CardId)
    val mappedAnswers =
        answers.associate { answer ->
            val cardId = CardId(answer.cardId)
            cardId to
                SessionAnswer(
                    cardId = cardId,
                    answer = enumValueOf<RecallAnswer>(answer.answer),
                    input = enumValueOf<AnswerInput>(answer.inputMethod),
                    answeredAtMillis = answer.answeredAtMillis,
                )
        }
    return StudySession.restore(
        StudySessionSnapshot(
            id = SessionId(session.id),
            cardIds = cardIds,
            position = SessionPosition(session.currentIndex, enumValueOf<SessionStage>(session.status)),
            answers = mappedAnswers,
            timing = SessionTiming(session.startedAtMillis, session.completedAtMillis),
        ),
    )
}

internal fun StudySession.toEntity(): StudySessionEntity =
    StudySessionEntity(
        id = id.value,
        cardIdsJson = databaseJson.encodeToString(cardIds.map { it.value }),
        currentIndex = index,
        status = stage.name,
        startedAtMillis = startedAtMillis,
        completedAtMillis = endedAtMillis,
    )

internal fun SessionAnswer.toEntity(
    sessionId: SessionId,
    startedAtMillis: Long,
): SessionAnswerEntity =
    SessionAnswerEntity(
        sessionId = sessionId.value,
        cardId = cardId.value,
        answer = answer.name,
        inputMethod = input.name,
        responseMillis = (answeredAtMillis - startedAtMillis).coerceAtLeast(0),
        answeredAtMillis = answeredAtMillis,
    )
