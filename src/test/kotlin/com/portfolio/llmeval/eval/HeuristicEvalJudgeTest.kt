package com.portfolio.llmeval.eval

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HeuristicEvalJudgeTest {

    private val judge = HeuristicEvalJudge()

    @Test
    fun `fully grounded answer has high faithfulness fact recall and no hallucination`() {
        val score = judge.evaluate(
            question = "What is the capital of France?",
            referenceContext = "Paris is the capital of France.",
            expectedFacts = listOf("Paris is the capital", "France"),
            actualAnswer = "Paris is the capital of France."
        )

        assertTrue(score.faithfulness >= 0.85)
        assertEquals(1.0, score.factRecall)
        assertFalse(score.hallucinated)
    }

    @Test
    fun `off topic answer has low faithfulness and is hallucinated`() {
        val score = judge.evaluate(
            question = "What is the capital of France?",
            referenceContext = "Paris is the capital of France.",
            expectedFacts = listOf("Paris is the capital"),
            actualAnswer = "Bananas grow in tropical climates."
        )

        assertTrue(score.faithfulness < 0.70)
        assertTrue(score.hallucinated)
    }
}
