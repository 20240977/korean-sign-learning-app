@file:Suppress("LongParameterList")

package com.feeling.koreansigns.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "content_pack")
data class ContentPackEntity(
    @PrimaryKey val id: Int = 1,
    val version: Long,
    val sha256: String,
)

@Entity(tableName = "content_card")
data class ContentCardEntity(
    @PrimaryKey val id: String,
    val korean: String,
    val romanization: String,
    @ColumnInfo(name = "category_id") val categoryId: String,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
    @ColumnInfo(name = "image_asset") val imageAsset: String,
    @ColumnInfo(name = "content_version") val contentVersion: Int,
    val published: Boolean,
)

@Entity(
    tableName = "card_translation",
    primaryKeys = ["card_id", "locale_tag"],
    foreignKeys = [
        ForeignKey(
            entity = ContentCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["card_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("card_id")],
)
data class CardTranslationEntity(
    @ColumnInfo(name = "card_id") val cardId: String,
    @ColumnInfo(name = "locale_tag") val localeTag: String,
    val meaning: String,
    val explanation: String,
    @ColumnInfo(name = "review_status") val reviewStatus: String,
)

@Entity(
    tableName = "audio_asset",
    primaryKeys = ["card_id", "provider"],
    foreignKeys = [
        ForeignKey(
            entity = ContentCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["card_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("card_id")],
)
data class AudioAssetEntity(
    @ColumnInfo(name = "card_id") val cardId: String,
    val provider: String,
    @ColumnInfo(name = "asset_path") val assetPath: String,
    @ColumnInfo(name = "mime_type") val mimeType: String,
    @ColumnInfo(name = "duration_ms") val durationMillis: Long,
    val sha256: String,
)

@Entity(
    tableName = "card_progress",
    foreignKeys = [
        ForeignKey(
            entity = ContentCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["card_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class CardProgressEntity(
    @PrimaryKey @ColumnInfo(name = "card_id") val cardId: String,
    @ColumnInfo(name = "last_answer") val lastAnswer: String?,
    @ColumnInfo(name = "seen_count") val seenCount: Int,
    val mastered: Boolean,
    val favorite: Boolean,
    @ColumnInfo(name = "last_seen_at") val lastSeenAtMillis: Long?,
    @ColumnInfo(name = "favorited_at") val favoritedAtMillis: Long?,
)

@Entity(tableName = "study_session")
data class StudySessionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "card_ids_json") val cardIdsJson: String,
    @ColumnInfo(name = "current_index") val currentIndex: Int,
    val status: String,
    @ColumnInfo(name = "started_at") val startedAtMillis: Long,
    @ColumnInfo(name = "completed_at") val completedAtMillis: Long?,
)

@Entity(
    tableName = "session_answer",
    primaryKeys = ["session_id", "card_id"],
    foreignKeys = [
        ForeignKey(
            entity = StudySessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ContentCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["card_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("session_id"), Index("card_id")],
)
data class SessionAnswerEntity(
    @ColumnInfo(name = "session_id") val sessionId: String,
    @ColumnInfo(name = "card_id") val cardId: String,
    val answer: String,
    @ColumnInfo(name = "input_method") val inputMethod: String,
    @ColumnInfo(name = "response_ms") val responseMillis: Long,
    @ColumnInfo(name = "answered_at") val answeredAtMillis: Long,
)

@Entity(
    tableName = "recent_card",
    foreignKeys = [
        ForeignKey(
            entity = ContentCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["card_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["sequence"], unique = true)],
)
data class RecentCardEntity(
    @PrimaryKey @ColumnInfo(name = "card_id") val cardId: String,
    val sequence: Long,
)
