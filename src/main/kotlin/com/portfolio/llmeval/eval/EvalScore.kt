package com.portfolio.llmeval.eval

data class EvalScore(
    val faithfulness: Double,
    val factRecall: Double,
    val relevance: Double,
    val hallucinated: Boolean,
    val reason: String
)
