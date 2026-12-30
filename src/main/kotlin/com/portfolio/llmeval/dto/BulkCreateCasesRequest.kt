package com.portfolio.llmeval.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty

data class BulkCreateCasesRequest(
    @field:NotEmpty
    val cases: List<@Valid CreateCaseRequest>
)
