package com.feeling.koreansigns.core.domain

import java.util.Locale

@JvmInline
value class CardId(
    val value: String,
) {
    init {
        require(value.matches(Regex("[a-z0-9]+(?:-[a-z0-9]+)*")))
    }
}

@JvmInline
value class SessionId(
    val value: String,
) {
    init {
        require(value.isNotBlank())
    }
}

@JvmInline
value class SessionSize(
    val value: Int,
) {
    init {
        if (value != SHORT_VALUE && value != STANDARD_VALUE && value != EXTENDED_VALUE) {
            throw InvalidSetSize(value)
        }
    }

    companion object {
        private const val SHORT_VALUE = 5
        private const val STANDARD_VALUE = 10
        private const val EXTENDED_VALUE = 20

        val SHORT = SessionSize(SHORT_VALUE)
        val STANDARD = SessionSize(STANDARD_VALUE)
        val EXTENDED = SessionSize(EXTENDED_VALUE)
    }
}

/** Canonical BCP 47 value; the supported-language list belongs to the content pack. */
class LocaleTag(
    tag: String,
) {
    val value: String

    init {
        require(tag.isNotBlank() && '_' !in tag)
        val locale = Locale.Builder().setLanguageTag(tag).build()
        require(locale.language.isNotBlank() && locale.language != "und")
        value = locale.toLanguageTag()
    }

    val language: String get() = value.substringBefore('-')

    override fun equals(other: Any?): Boolean = other is LocaleTag && value == other.value

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value
}

enum class CategoryId { TRANSPORT, FOOD, STAY, DAILY, SAFETY }

enum class RecallAnswer { I_KNOW, NOT_YET }

enum class AnswerInput { SWIPE, BUTTON, ACCESSIBILITY }

enum class VoiceProvider { TYPECAST, GEMINI, LEGACY }

enum class ReviewStatus { DRAFT, SELF_REVIEWED, NATIVE_REVIEWED, APPROVED }

data class ContentCard(
    val id: CardId,
    val korean: String,
    val romanization: String,
    val category: CategoryId,
    val sortOrder: Int,
    val imagePath: String,
    val published: Boolean = true,
) {
    init {
        require(korean.isNotBlank() && romanization.isNotBlank())
        require(sortOrder >= 0)
        require(isAssetPath(imagePath))
    }
}

data class CardTranslation(
    val meaning: String,
    val explanation: String,
    val reviewStatus: ReviewStatus = ReviewStatus.DRAFT,
) {
    init {
        require(meaning.isNotBlank() && explanation.isNotBlank())
    }
}

/** verified means existence, header and manifest hash have all been checked by the asset adapter. */
data class AudioSource(
    val provider: VoiceProvider,
    val assetPath: String,
    val mimeType: String,
    val verified: Boolean,
) {
    init {
        require(isAssetPath(assetPath))
    }
}

internal fun isAssetPath(path: String): Boolean =
    path.isNotBlank() &&
        !path.startsWith('/') &&
        ':' !in path &&
        '\\' !in path &&
        path.split('/').none { it == ".." || it == "." || it.isEmpty() }

data class CardProgress(
    val cardId: CardId,
    val lastAnswer: RecallAnswer? = null,
    val seenCount: Int = 0,
    val favorite: Boolean = false,
    val lastSeenAtMillis: Long? = null,
    val mastered: Boolean = false,
) {
    init {
        require(seenCount >= 0)
        require(lastSeenAtMillis == null || lastSeenAtMillis >= 0)
    }
}

class NoCardsAvailable : IllegalStateException("No published cards match this selection")

class InvalidSetSize(
    value: Int,
) : IllegalArgumentException("Unsupported session size: $value")

class MissingTranslation : IllegalStateException("No usable translation is available")

class StudyConflict(
    message: String,
) : IllegalStateException(message)
