package com.feeling.koreansigns.core.domain

object SessionSelectionPolicy {
    fun select(
        cards: List<ContentCard>,
        requestedSize: SessionSize,
        category: CategoryId? = null,
        interests: Set<CategoryId> = emptySet(),
        firstSession: Boolean = false,
    ): List<CardId> {
        require(cards.map { it.id }.distinct().size == cards.size) { "Duplicate content IDs" }
        val selected =
            cards
                .filter { card ->
                    card.published &&
                        when {
                            category != null -> card.category == category
                            firstSession && interests.isNotEmpty() -> card.category in interests
                            else -> true
                        }
                }.sortedWith(compareBy<ContentCard> { it.sortOrder }.thenBy { it.id.value })
                .take(requestedSize.value)
                .map { it.id }
        if (selected.isEmpty()) throw NoCardsAvailable()
        return selected
    }
}

object MasteryPolicy {
    private const val REQUIRED_COMPLETED_SESSIONS = 2

    fun isMastered(
        lastAnswer: RecallAnswer?,
        completedKnownSessions: Collection<SessionId>,
    ): Boolean = isMastered(lastAnswer, completedKnownSessions.toSet().size)

    fun isMastered(
        lastAnswer: RecallAnswer?,
        completedKnownSessionCount: Int,
    ): Boolean = lastAnswer == RecallAnswer.I_KNOW && completedKnownSessionCount >= REQUIRED_COMPLETED_SESSIONS
}

object RecentPolicy {
    private const val LIMIT = 100

    fun reveal(
        history: List<CardId>,
        card: CardId,
    ): List<CardId> = (listOf(card) + history).distinct().take(LIMIT)
}

object LocaleResolutionPolicy {
    fun resolve(
        requested: LocaleTag,
        translations: Map<LocaleTag, CardTranslation>,
    ): CardTranslation =
        translations[requested] ?: translations[LocaleTag(requested.language)]
            ?: translations[LocaleTag("en")] ?: throw MissingTranslation()
}

object AudioSourceResolutionPolicy {
    fun resolve(
        preferred: VoiceProvider,
        sources: List<AudioSource>,
    ): AudioSource? {
        val fallbackOrder =
            listOf(
                VoiceProvider.TYPECAST,
                VoiceProvider.GEMINI,
                VoiceProvider.LEGACY,
            )
        val priority = (listOf(preferred) + fallbackOrder).distinct()
        return priority.firstNotNullOfOrNull { provider ->
            sources.firstOrNull {
                it.provider == provider &&
                    it.verified &&
                    it.mimeType in setOf("audio/mpeg", "audio/wav")
            }
        }
    }
}
