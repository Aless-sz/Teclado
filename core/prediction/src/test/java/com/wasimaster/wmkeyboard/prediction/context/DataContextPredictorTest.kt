package com.wasimaster.wmkeyboard.prediction.context

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class DataContextPredictorTest {

    @Test
    fun visibleScreenWordsRankAheadOfUnrelatedCandidates() {
        val ranked = DataContextPredictor.rank(
            candidates = listOf("hola", "Minecraft", "mañana"),
            context = DataContextPredictor.createSnapshot("Abriendo Minecraft ahora"),
            locale = Locale("es", "CL"),
        )

        assertEquals(listOf("Minecraft", "hola", "mañana"), ranked.map { it.word })
    }

    @Test
    fun recentConversationProvidesASecondaryContextBoost() {
        val ranked = DataContextPredictor.rank(
            candidates = listOf("hola", "partida", "juego"),
            context = DataContextPredictor.createSnapshot(
                visibleText = "El juego comienza pronto",
                recentConversation = "¿Jugamos otra partida?",
            ),
            locale = Locale("es", "CL"),
        )

        assertEquals(listOf("juego", "partida", "hola"), ranked.map { it.word })
    }

    @Test
    fun matchingIsCaseInsensitiveAndUnicodeNormalized() {
        val ranked = DataContextPredictor.rank(
            candidates = listOf("CAFÉ", "té"),
            context = DataContextPredictor.createSnapshot("Tomemos café"),
            locale = Locale("es", "CL"),
        )

        assertEquals("CAFÉ", ranked.first().word)
    }

    @Test
    fun expiredContextDoesNotChangeOriginalCandidateOrder() {
        val captured = 1_000_000L
        val context = DataContextPredictor.ContextSnapshot(
            visibleText = "Minecraft",
            capturedAtNanos = captured,
        )

        val ranked = DataContextPredictor.rank(
            candidates = listOf("hola", "Minecraft"),
            context = context,
            locale = Locale("es", "CL"),
            nowNanos = captured + DataContextPredictor.MAX_AGE_MILLIS * 1_000_000L + 1L,
        )

        assertEquals(listOf("hola", "Minecraft"), ranked.map { it.word })
    }

    @Test
    fun snapshotRedactsEmailPhoneAndLabelledSecrets() {
        val snapshot = DataContextPredictor.createSnapshot(
            "Contacta a ana@example.com o +56912345678. password: secreto Minecraft"
        )

        assertFalse(snapshot.visibleText.contains("ana@example.com"))
        assertFalse(snapshot.visibleText.contains("+56912345678"))
        assertFalse(snapshot.visibleText.contains("secreto"))
        assertTrue(snapshot.visibleText.contains("Minecraft"))
    }

    @Test
    fun emptyCandidatesReturnAnEmptyList() {
        assertEquals(
            emptyList<DataContextPredictor.RankedSuggestion>(),
            DataContextPredictor.rank(emptyList(), DataContextPredictor.createSnapshot("")),
        )
    }
}
