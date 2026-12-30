package com.portfolio.llmeval.eval

import org.springframework.stereotype.Component
import java.util.Locale
import kotlin.math.round

@Component
class HeuristicEvalJudge : EvalJudge {

    override fun evaluate(
        question: String,
        referenceContext: String,
        expectedFacts: List<String>,
        actualAnswer: String
    ): EvalScore {
        val answerTokens = tokenize(actualAnswer)
        val answerTokenSet = answerTokens.toSet()
        val factTokens = expectedFacts.map(::tokenize)
        val recalledCount = factTokens.count { tokens ->
            if (tokens.isEmpty()) {
                true
            } else {
                tokens.count { it in answerTokenSet }.toDouble() / tokens.size >= 0.60
            }
        }
        val factRecall = if (expectedFacts.isEmpty()) {
            1.0
        } else {
            recalledCount.toDouble() / expectedFacts.size
        }

        val groundingTokens = tokenize(referenceContext).toMutableSet()
        factTokens.flatten().forEach(groundingTokens::add)
        val faithfulness = if (answerTokens.isEmpty()) {
            0.0
        } else {
            answerTokens.count { it in groundingTokens }.toDouble() / answerTokens.size
        }

        val questionTokens = tokenize(question)
        val relevance = if (questionTokens.isEmpty()) {
            1.0
        } else {
            questionTokens.count { it in answerTokenSet }.toDouble() / questionTokens.size
        }

        val roundedFaithfulness = roundToFour(faithfulness)
        val roundedFactRecall = roundToFour(factRecall)
        val roundedRelevance = roundToFour(relevance)
        val hallucinated = roundedFaithfulness < 0.70
        val reason =
            "Recalled $recalledCount/${expectedFacts.size} expected facts; " +
                "grounding=$roundedFaithfulness; hallucinated=$hallucinated"

        return EvalScore(
            faithfulness = roundedFaithfulness,
            factRecall = roundedFactRecall,
            relevance = roundedRelevance,
            hallucinated = hallucinated,
            reason = reason
        )
    }

    private fun tokenize(text: String): List<String> =
        text.lowercase(Locale.ENGLISH)
            .replace(Regex("[^a-z0-9]+"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 && it !in STOP_WORDS }

    private fun roundToFour(value: Double): Double =
        round(value * 10_000) / 10_000

    private companion object {
        val STOP_WORDS = setOf(
            "the", "and", "for", "that", "with", "are", "was", "were", "this",
            "from", "have", "has", "not", "but", "you", "your", "can", "will",
            "about", "into", "our"
        )
    }
}
