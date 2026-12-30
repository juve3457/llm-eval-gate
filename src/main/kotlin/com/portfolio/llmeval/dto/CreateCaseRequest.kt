package com.portfolio.llmeval.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class CreateCaseRequest(
    @field:NotBlank
    val question: String,

    @field:NotBlank
    val referenceContext: String,

    @field:NotEmpty
    val expectedFacts: List<String>
)
