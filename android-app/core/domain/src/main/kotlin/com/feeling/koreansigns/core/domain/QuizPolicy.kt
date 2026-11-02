package com.feeling.koreansigns.core.domain

import kotlin.random.Random

data class QuizQuestion(
    val cardId: CardId,
    val options: List<CardId>,
) {
    init {
        require(options.size == QuizPolicy.OPTION_COUNT) { "A quiz question needs four options." }
        require(options.distinct().size == options.size) { "Quiz options must be distinct." }
        require(cardId in options) { "The answer must be one of the options." }
    }

    val answerIndex: Int get() = options.indexOf(cardId)
}

data class QuizProgress(
    val totalXp: Int = 0,
    val bestCombo: Int = 0,
    val lastDailyEpochDay: Long? = null,
) {
    val level: Int get() = 1 + totalXp / QuizPolicy.XP_PER_LEVEL
    val xpIntoLevel: Int get() = totalXp % QuizPolicy.XP_PER_LEVEL
}

// Four-choice sign quiz: same-category distractors first so questions are not trivially easy.
object QuizPolicy {
    const val OPTION_COUNT = 4
    const val DAILY_QUESTIONS = 5
    const val XP_PER_LEVEL = 100
    private const val BASE_XP = 10
    private const val COMBO_BONUS = 5
    private const val MAX_BONUS_STEPS = 4
    private const val SEED_MULTIPLIER = 31
    private const val SEED_OFFSET = 7

    fun questions(
        cards: List<ContentCard>,
        count: Int = DAILY_QUESTIONS,
        category: CategoryId? = null,
        seed: Long,
    ): List<QuizQuestion> {
        require(cards.map { it.id }.distinct().size >= OPTION_COUNT) { "At least four cards are needed for a quiz." }
        val random = Random(seed)
        val pool = cards.filter { category == null || it.category == category }
        return pool.shuffled(random).take(count).map { answer ->
            val sameCategory = cards.filter { it.category == answer.category && it.id != answer.id }.shuffled(random)
            val others = cards.filter { it.category != answer.category }.shuffled(random)
            val distractors = (sameCategory + others).map { it.id }.distinct().take(OPTION_COUNT - 1)
            QuizQuestion(answer.id, (distractors + answer.id).shuffled(random))
        }
    }

    // Combo is the number of consecutive correct answers including this one.
    fun xpFor(combo: Int): Int {
        if (combo <= 0) return 0
        return BASE_XP + COMBO_BONUS * (combo - 1).coerceAtMost(MAX_BONUS_STEPS)
    }

    fun dailySeed(epochDay: Long): Long = epochDay * SEED_MULTIPLIER + SEED_OFFSET
}
