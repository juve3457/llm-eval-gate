package com.portfolio.llmeval.dto

import java.time.Instant

data class DatasetResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val caseCount: Int,
    val createdAt: Instant
)
