package com.feeling.koreansigns.core.data.db

import androidx.room.Embedded
import androidx.room.Relation

data class CardRecord(
    @Embedded val card: ContentCardEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "card_id",
    )
    val translations: List<CardTranslationEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "card_id",
    )
    val audioAssets: List<AudioAssetEntity>,
)

data class SessionRecord(
    @Embedded val session: StudySessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "session_id",
    )
    val answers: List<SessionAnswerEntity>,
)
