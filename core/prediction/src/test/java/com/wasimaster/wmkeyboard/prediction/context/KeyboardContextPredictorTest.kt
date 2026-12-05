package com.wasimaster.wmkeyboard.prediction.context

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class KeyboardContextPredictorTest {

    @Test
    fun visibleScreenWordsRankAheadOfUnrelatedCandidates() {
        val ranked = KeyboardContextPredictor.rank(
            candidates = listOf("hola", "Minecraft", "mañana"),
            context = KeyboardContextPredictor.createSnapshot("Abriendo Minecraft ahora"),
            locale = Locale("es", "CL"),
        )

        assertEquals(listOf("Minecraft", "hola", "mañana"), ranked.map { it.word })
    }

    @Test
    fun recentConversationProvidesASecondaryContextBoost() {
        val ranked = KeyboardContextPredictor.rank(
            candidates = listOf("hola", "partida", "juego"),
            context = KeyboardContextPredictor.createSnapshot(
                visibleText = "El juego comienza pronto",
                recentConversation = "¿Jugamos otra partida?",
            ),
            locale = Locale("es", "CL"),
        )

        assertEquals(listOf("juego", "partida", "hola"), ranked.map { it.word })
    }

    @Test
    fun matchingIsCaseInsensitiveAndUnicodeNormalized() {
        val ranked = KeyboardContextPredictor.rank(
            candidates = listOf("CAFÉ", "té"),
            context = KeyboardContextPredictor.createSnapshot("Tomemos café"),
            locale = Locale("es", "CL"),
        )

        assertEquals("CAFÉ", ranked.first().word)
    }

    @Test
    fun expiredContextDoesNotChangeOriginalCandidateOrder() {
        val captured = 1_000_000L
        val context = KeyboardContextPredictor.ContextSnapshot(
            visibleText = "Minecraft",
            capturedAtNanos = captured,
        )

        val ranked = KeyboardContextPredictor.rank(
            candidates = listOf("hola", "Minecraft"),
            context = context,
            locale = Locale("es", "CL"),
            nowNanos = captured + KeyboardContextPredictor.MAX_AGE_MILLIS * 1_000_000L + 1L,
        )

        assertEquals(listOf("hola", "Minecraft"), ranked.map { it.word })
    }

    @Test
    fun snapshotRedactsEmailPhoneAndLabelledSecrets() {
        val snapshot = KeyboardContextPredictor.createSnapshot(
            "Contacta a ana@example.com o +56912345678. password: secreto Minecraft"
        )

        assertFalse(snapshot.visibleText.contains("ana@example.com"))
        assertFalse(snapshot.visibleText.contains("+56912345678"))
        assertFalse(snapshot.visibleText.contains("secreto"))
        assertTrue(snapshot.visibleText.contains("Minecraft"))
    }

    @Test
    fun quotedLabelledSecretsAreRemovedAsCompleteValues() {
        val snapshot = KeyboardContextPredictor.createSnapshot(
            """password: "***REDACTED_SECRET_ASSIGNMENT***,orchid"; CVV='secret, phrase'; password: secreto Minecraft"""
        )

        assertFalse(snapshot.visibleText.contains("REDACTED_SECRET_ASSIGNMENT"))
        assertFalse(snapshot.visibleText.contains("orchid"))
        assertFalse(snapshot.visibleText.contains("secret"))
        assertFalse(snapshot.visibleText.contains("phrase"))
        assertFalse(snapshot.visibleText.contains("secreto"))
        assertTrue(snapshot.visibleText.contains("Minecraft"))
    }

    @Test
    fun identifiersInsideLabelledValuesCannotExposeFragments() {
        val snapshot = KeyboardContextPredictor.createSnapshot(
            visibleText = "password: rose12345678orchid keep",
            recentConversation = "clave=rose@example.org/orchid keep",
        )
        assertEquals("keep", snapshot.visibleText.trim())
        assertEquals("keep", snapshot.recentConversation.trim())
    }

    @Test
    fun emptyCandidatesReturnAnEmptyList() {
        assertEquals(
            emptyList<KeyboardContextPredictor.RankedSuggestion>(),
            KeyboardContextPredictor.rank(emptyList(), KeyboardContextPredictor.createSnapshot("")),
        )
    }
}
