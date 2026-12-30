package com.portfolio.llmeval.dto

data class EvalResultResponse(
    val id: Long,
    val caseId: Long,
    val question: String,
    val actualAnswer: String,
    val latencyMs: Long,
    val faithfulness: Double,
    val factRecall: Double,
    val relevance: Double,
    val hallucinated: Boolean,
    val reason: String?
)
