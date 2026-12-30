package com.portfolio.llmeval.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size

data class CreateEvalRunRequest(
    val datasetId: Long,

    @field:NotBlank
    @field:Size(max = 100)
    val modelName: String,

    @field:NotBlank
    @field:Size(max = 100)
    val promptVersion: String,

    @field:NotEmpty
    val outputs: List<@Valid ModelOutputItem>
)
