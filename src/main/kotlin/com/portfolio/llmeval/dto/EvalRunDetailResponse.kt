package com.portfolio.llmeval.dto

import com.portfolio.llmeval.domain.GateStatus
import java.time.Instant

data class EvalRunDetailResponse(
    val id: Long,
    val datasetId: Long,
    val datasetName: String,
    val modelName: String,
    val promptVersion: String,
    val gateStatus: GateStatus,
    val totalCases: Int,
    val avgFaithfulness: Double,
    val avgFactRecall: Double,
    val avgRelevance: Double,
    val hallucinationRate: Double,
    val p95LatencyMs: Long,
    val createdAt: Instant,
    val results: List<EvalResultResponse>
)
