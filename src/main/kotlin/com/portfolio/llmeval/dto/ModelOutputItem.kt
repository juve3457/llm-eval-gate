package com.portfolio.llmeval.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class ModelOutputItem(
    val caseId: Long,

    @field:NotBlank
    val actualAnswer: String,

    @field:Min(0)
    val latencyMs: Long
)
