package com.feeling.koreansigns.core.domain

// Matches on-device OCR text against the bundled cards, so a photo can be explained without any network or AI service.
object SignTextMatcher {
    const val MAX_MATCHES = 5
    private const val MIN_CONTAINED_LENGTH = 2

    fun normalize(text: String): String = text.filter { it.isLetterOrDigit() }.lowercase()

    // Exact line matches come first, then cards whose text appears inside the photo text (longest first).
    fun match(
        lines: List<String>,
        cards: List<ContentCard>,
    ): List<ContentCard> {
        val normalizedLines = lines.map(::normalize).filter { it.isNotEmpty() }
        if (normalizedLines.isEmpty()) return emptyList()
        val whole = normalizedLines.joinToString("")
        val keyed = cards.map { it to normalize(it.korean) }.filter { it.second.isNotEmpty() }
        val exact = keyed.filter { (_, key) -> key in normalizedLines }.map { it.first }
        val contained =
            keyed
                .filter { (card, key) -> card !in exact && key.length >= MIN_CONTAINED_LENGTH && key in whole }
                .sortedByDescending { it.second.length }
                .map { it.first }
        return (exact + contained).distinctBy { it.id }.take(MAX_MATCHES)
    }
}
