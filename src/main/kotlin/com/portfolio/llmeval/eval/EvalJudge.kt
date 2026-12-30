package com.portfolio.llmeval.eval

interface EvalJudge {
    fun evaluate(
        question: String,
        referenceContext: String,
        expectedFacts: List<String>,
        actualAnswer: String
    ): EvalScore
}
