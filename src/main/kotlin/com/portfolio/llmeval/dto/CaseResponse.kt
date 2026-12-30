package com.portfolio.llmeval.dto

import java.time.Instant

data class CaseResponse(
    val id: Long,
    val datasetId: Long,
    val question: String,
    val referenceContext: String,
    val expectedFacts: List<String>,
    val createdAt: Instant
)
