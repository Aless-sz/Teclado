package com.wasimaster.wmkeyboard.prediction.context

import java.text.Normalizer
import java.util.Locale

/**
 * Ranks suggestions using text the caller has explicitly collected as context.
 *
 * This class never reads the screen, accesses an AccessibilityService, or stores
 * text outside the supplied snapshot. The caller is responsible for consent,
 * sensitive-field checks, and clearing the snapshot when its session ends.
 */
object KeyboardContextPredictor {

    /** Context snapshots expire quickly and are never persisted by this class. */
    const val MAX_AGE_MILLIS = 30_000L
    private const val MAX_CONTEXT_CHARS = 4_000
    private const val MAX_AGE_NANOS = MAX_AGE_MILLIS * 1_000_000L

    data class ContextSnapshot(
        val visibleText: String = "",
        val recentConversation: String = "",
        val appPackage: String? = null,
        val capturedAtNanos: Long = System.nanoTime(),
    )

    data class RankedSuggestion(
        val word: String,
        val score: Double,
    )

    private val tokenRegex = Regex("[\\p{L}\\p{M}\\p{N}]+")
    private val emailRegex = Regex("(?i)\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b")
    private val phoneOrLongNumberRegex = Regex("\\+?\\d[\\d .()/-]{6,}\\d")
    private val quotedLabelledSecretRegex = Regex(
        """(?i)\\b(?:password|contraseña|clave|pin|cvv|cvc|security code|código de seguridad)\\s*[:=]\\s*(?:"(?:\\\\.|[^"\\\\])*"|'(?:\\\\.|[^'\\\\])*')"""
    )
    private val labelledSecretRegex = Regex(
        "(?i)\\b(?:password|contraseña|clave|pin|cvv|cvc|security code|código de seguridad)\\s*[:=]\\s*[^\\s,;]+"
    )

    /**
     * Builds a short-lived snapshot after removing common direct identifiers
     * and labelled secrets. The caller must still gate capture on explicit
     * user action and the current editor's privacy state.
     */
    fun createSnapshot(
        visibleText: String,
        appPackage: String? = null,
        recentConversation: String = "",
    ): ContextSnapshot = ContextSnapshot(
        visibleText = sanitize(visibleText).takeLast(MAX_CONTEXT_CHARS),
        recentConversation = sanitize(recentConversation).takeLast(MAX_CONTEXT_CHARS),
        appPackage = appPackage,
    )

    /**
     * Adds a contextual boost to candidates already produced by the keyboard's
     * existing language model. It does not replace the base prediction engine.
     * Expired snapshots are ignored, preserving the engine's original order.
     */
    fun isFresh(context: ContextSnapshot, nowNanos: Long = System.nanoTime()): Boolean =
        nowNanos >= context.capturedAtNanos &&
            nowNanos - context.capturedAtNanos <= MAX_AGE_NANOS

    fun rank(
        candidates: List<String>,
        context: ContextSnapshot,
        locale: Locale = Locale.getDefault(),
        nowNanos: Long = System.nanoTime(),
    ): List<RankedSuggestion> {
        if (candidates.isEmpty()) return emptyList()
        if (!isFresh(context, nowNanos)) {
            return candidates.mapIndexed { index, word ->
                RankedSuggestion(word, -index * 0.0001)
            }
        }

        val visible = normalize(sanitize(context.visibleText).takeLast(MAX_CONTEXT_CHARS), locale)
        val conversation = normalize(sanitize(context.recentConversation).takeLast(MAX_CONTEXT_CHARS), locale)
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

    private fun sanitize(value: String): String = value
        .replace(emailRegex, " ")
        .replace(phoneOrLongNumberRegex, " ")
        // Remove complete quoted assignments first so commas and semicolons
        // inside a quoted secret cannot leave a suffix available to ranking.
        .replace(quotedLabelledSecretRegex, " ")
        .replace(labelledSecretRegex, " ")

    private fun normalize(value: String, locale: Locale): String =
        Normalizer.normalize(value.lowercase(locale), Normalizer.Form.NFKC)

    private fun tokens(value: String): List<String> =
        tokenRegex.findAll(value).map { it.value }.toList()
}
