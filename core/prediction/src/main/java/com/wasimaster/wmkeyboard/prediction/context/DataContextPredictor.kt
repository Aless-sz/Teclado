package com.wasimaster.wmkeyboard.prediction.context

import java.text.Normalizer
import java.util.Locale

/**
 * Ranks suggestions using text the caller has explicitly collected as context.
 *
 * This class never reads the screen, accesses an AccessibilityService, or stores
 * text. The caller is responsible for consent, sensitive-field checks, and
 * passing only a short-lived context snapshot.
 */
object DataContextPredictor {

    data class ContextSnapshot(
        val visibleText: String = "",
        val recentConversation: String = "",
        val appPackage: String? = null,
    )

    data class RankedSuggestion(
        val word: String,
        val score: Double,
    )

    private val tokenRegex = Regex("[\\p{L}\\p{M}\\p{N}]+")
    private const val MAX_CONTEXT_CHARS = 4_000

    /**
     * Adds a contextual boost to candidates already produced by the keyboard's
     * existing language model. It does not replace the base prediction engine.
     */
    fun rank(
        candidates: List<String>,
        context: ContextSnapshot,
        locale: Locale = Locale.getDefault(),
    ): List<RankedSuggestion> {
        if (candidates.isEmpty()) return emptyList()

        val visible = normalize(context.visibleText.takeLast(MAX_CONTEXT_CHARS), locale)
        val conversation = normalize(context.recentConversation.takeLast(MAX_CONTEXT_CHARS), locale)
        val visibleWords = tokens(visible).toSet()
        val conversationWords = tokens(conversation).toSet()

        return candidates.mapIndexed { index, candidate ->
            val normalized = normalize(candidate, locale)
            val visibleBoost = if (normalized in visibleWords) 2.0 else 0.0
            val conversationBoost = if (normalized in conversationWords) 1.0 else 0.0
            // Stable tie-break: preserve the original engine's ordering.
            RankedSuggestion(candidate, visibleBoost + conversationBoost - index * 0.0001)
        }.sortedByDescending { it.score }
    }

    private fun normalize(value: String, locale: Locale): String =
        Normalizer.normalize(value.lowercase(locale), Normalizer.Form.NFKC)

    private fun tokens(value: String): List<String> =
        tokenRegex.findAll(value).map { it.value }.toList()
}
