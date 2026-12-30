package com.portfolio.llmeval.dto

data class RunComparisonResponse(
    val baseline: EvalRunResponse,
    val candidate: EvalRunResponse,
    val deltaFaithfulness: Double,
    val deltaFactRecall: Double,
    val deltaRelevance: Double,
    val deltaHallucinationRate: Double,
    val deltaP95LatencyMs: Long,
    val regressionDetected: Boolean
)
