package com.wasimaster.wmkeyboard.prediction.context

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class DataContextPredictorTest {

    @Test
    fun visibleScreenWordsRankAheadOfUnrelatedCandidates() {
        val ranked = DataContextPredictor.rank(
            candidates = listOf("hola", "Minecraft", "mañana"),
            context = DataContextPredictor.ContextSnapshot(
                visibleText = "Abriendo Minecraft ahora",
            ),
            locale = Locale("es", "CL"),
        )

        assertEquals(listOf("Minecraft", "hola", "mañana"), ranked.map { it.word })
    }

    @Test
    fun recentConversationProvidesASecondaryContextBoost() {
        val ranked = DataContextPredictor.rank(
            candidates = listOf("hola", "partida", "juego"),
            context = DataContextPredictor.ContextSnapshot(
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
            context = DataContextPredictor.ContextSnapshot(visibleText = "Tomemos café"),
            locale = Locale("es", "CL"),
        )

        assertEquals("CAFÉ", ranked.first().word)
    }

    @Test
    fun emptyCandidatesReturnAnEmptyList() {
        assertEquals(
            emptyList<DataContextPredictor.RankedSuggestion>(),
            DataContextPredictor.rank(emptyList(), DataContextPredictor.ContextSnapshot()),
        )
    }
}
