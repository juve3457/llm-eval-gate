package com.portfolio.llmeval.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateDatasetRequest(
    @field:NotBlank
    @field:Size(max = 150)
    val name: String,

    @field:Size(max = 500)
    val description: String? = null
)
